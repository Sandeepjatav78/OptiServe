package com.optiserve.inventory.bo.impl;

import com.optiserve.common.db.Transaction;
import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.inventory.bo.InventoryRequestBO;
import com.optiserve.inventory.dao.FloorStockDao;
import com.optiserve.inventory.dao.InternalRequestDao;
import com.optiserve.inventory.dao.ItemDao;
import com.optiserve.inventory.entity.FloorStock;
import com.optiserve.inventory.entity.InternalRequest;
import com.optiserve.inventory.entity.Item;
import com.optiserve.task.bo.TaskBO;
import com.optiserve.task.dao.TaskTemplateDao;
import com.optiserve.task.entity.Task;
import com.optiserve.task.entity.TaskSource;
import com.optiserve.task.entity.TaskTemplate;
import com.optiserve.task.entity.TemplateCategory;

/** Request -> accept (stock moves, delivery task) or reject. */
public class InventoryRequestBOImpl implements InventoryRequestBO {

    private static final String DELIVERY_TEMPLATE = "Stock Delivery";
    private static final short FIRST_FLOOR = 1;
    private static final short LAST_FLOOR = 5;

    private final Transaction transaction;
    private final InternalRequestDao internalRequestDao;
    private final ItemDao itemDao;
    private final FloorStockDao floorStockDao;
    private final TaskTemplateDao taskTemplateDao;
    private final TaskBO taskBO;

    public InventoryRequestBOImpl(Transaction transaction, InternalRequestDao internalRequestDao, ItemDao itemDao,
                                  FloorStockDao floorStockDao, TaskTemplateDao taskTemplateDao, TaskBO taskBO) {
        this.transaction = transaction;
        this.internalRequestDao = internalRequestDao;
        this.itemDao = itemDao;
        this.floorStockDao = floorStockDao;
        this.taskTemplateDao = taskTemplateDao;
        this.taskBO = taskBO;
    }

    public InternalRequest request(Long itemId, Integer qty, Short floorNo, String reason, Long userId) {
        if (qty == null || qty <= 0) {
            throw new BusinessRuleException("Quantity must be greater than zero");
        }
        if (floorNo == null || floorNo < FIRST_FLOOR || floorNo > LAST_FLOOR) {
            throw new BusinessRuleException("Floor must be between " + FIRST_FLOOR + " and " + LAST_FLOOR);
        }
        if (itemDao.findById(itemId).isEmpty()) {
            throw new BusinessRuleException("Item " + itemId + " does not exist");
        }

        InternalRequest request = new InternalRequest();
        request.setItemId(itemId);
        request.setQtyRequested(qty);
        request.setFloorNo(floorNo);
        request.setReason(reason);
        request.setRequestedBy(userId);
        return internalRequestDao.insert(request);
    }

    public Task accept(Long requestId, Integer qtyApproved, Long userId) {
        InternalRequest request = findPending(requestId);
        if (qtyApproved == null || qtyApproved < 1 || qtyApproved > request.getQtyRequested()) {
            throw new BusinessRuleException("The approved quantity must be between 1 and " + request.getQtyRequested());
        }
        Item item = itemDao.findById(request.getItemId())
                .orElseThrow(() -> new BusinessRuleException("Item " + request.getItemId() + " does not exist"));
        if (item.getCentralQty() < qtyApproved) {
            throw new BusinessRuleException("Not enough stock of " + item.getName() + ": the central store has " + item.getCentralQty()
                    + ", you want to give " + qtyApproved);
        }
        TaskTemplate delivery = findDeliveryTemplate();

        return transaction.call(() -> {
            itemDao.adjustCentralQty(item.getItemId(), -qtyApproved);
            addToFloorStock(item.getItemId(), request.getFloorNo(), qtyApproved);
            internalRequestDao.accept(requestId, qtyApproved, userId);

            Task task = taskBO.createFloorTask(delivery.getTemplateId(), TaskSource.INTERNAL_REQUEST, request.getRequestCode(),
                    request.getFloorNo(), "Deliver " + qtyApproved + " x " + item.getName() + " to floor " + request.getFloorNo(),
                    null, userId);
            internalRequestDao.linkDeliveryTask(requestId, task.getTaskId());
            return task;
        });
    }

    public void reject(Long requestId, Long userId) {
        findPending(requestId);
        internalRequestDao.reject(requestId, userId);
    }

    private InternalRequest findPending(Long requestId) {
        InternalRequest request = internalRequestDao.findById(requestId)
                .orElseThrow(() -> new BusinessRuleException("Request " + requestId + " does not exist"));
        if (request.getDecision() != null) {
            throw new BusinessRuleException("Request " + request.getRequestCode() + " is already " + request.getDecision());
        }
        return request;
    }

    private void addToFloorStock(Long itemId, Short floorNo, int qty) {
        FloorStock stock = floorStockDao.findById(itemId, floorNo).orElse(null);
        if (stock == null) {
            FloorStock first = new FloorStock();
            first.setItemId(itemId);
            first.setFloorNo(floorNo);
            first.setQty(qty);
            floorStockDao.insert(first);
        } else {
            floorStockDao.updateQty(itemId, floorNo, stock.getQty() + qty);
        }
    }

    private TaskTemplate findDeliveryTemplate() {
        for (TaskTemplate template : taskTemplateDao.findByCategory(TemplateCategory.INVENTORY)) {
            if (DELIVERY_TEMPLATE.equals(template.getName())) {
                return template;
            }
        }
        throw new BusinessRuleException("The task template '" + DELIVERY_TEMPLATE + "' is missing");
    }
}
