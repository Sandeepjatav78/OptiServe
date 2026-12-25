package com.optiserve.console.menu;

import com.optiserve.auth.bo.Session;
import com.optiserve.auth.entity.Role;
import com.optiserve.common.util.ConsoleInput;
import com.optiserve.common.util.TablePrinter;
import com.optiserve.common.util.Validation;
import com.optiserve.inventory.bo.InventoryRequestBO;
import com.optiserve.inventory.dao.FloorStockDao;
import com.optiserve.inventory.dao.InternalRequestDao;
import com.optiserve.inventory.dao.ItemDao;
import com.optiserve.inventory.dao.VendorDao;
import com.optiserve.inventory.dao.VendorOrderDao;
import com.optiserve.inventory.entity.FloorStock;
import com.optiserve.inventory.entity.InternalRequest;
import com.optiserve.inventory.entity.Item;
import com.optiserve.inventory.entity.OrderType;
import com.optiserve.inventory.entity.Sector;
import com.optiserve.inventory.entity.Unit;
import com.optiserve.inventory.entity.Vendor;
import com.optiserve.task.entity.Task;
import com.optiserve.inventory.entity.VendorOrder;

import java.util.List;

/** Console menu for the Inventory tables. */
public class InventoryMenu {

    private final VendorDao vendorDao;
    private final ItemDao itemDao;
    private final FloorStockDao floorStockDao;
    private final InternalRequestDao internalRequestDao;
    private final VendorOrderDao vendorOrderDao;
    private final InventoryRequestBO inventoryRequestBO;

    public InventoryMenu(VendorDao vendorDao, ItemDao itemDao, FloorStockDao floorStockDao, InternalRequestDao internalRequestDao, VendorOrderDao vendorOrderDao,
                         InventoryRequestBO inventoryRequestBO) {
        this.vendorDao = vendorDao;
        this.itemDao = itemDao;
        this.floorStockDao = floorStockDao;
        this.internalRequestDao = internalRequestDao;
        this.vendorOrderDao = vendorOrderDao;
        this.inventoryRequestBO = inventoryRequestBO;
    }

    public void vendorMenu() {
        CrudMenu.create("Vendors", vendorDao, this::printVendors,
                        () -> ConsoleInput.readLong("vendor id", true, null),
                        Vendor::new, this::readVendor)
                .add("Find by sector", () -> printVendors(vendorDao.findBySector(ConsoleInput.readEnum("sector", true, null, Sector.class))))
                .show();
    }

    private Vendor readVendor(Vendor row) {
        row.setName(ConsoleInput.readString("name", true, row.getName()));
        row.setSector(ConsoleInput.readEnum("sector", true, row.getSector(), Sector.class));
        row.setContactPerson(ConsoleInput.readString("contact person", false, row.getContactPerson(), Validation::name));
        row.setPhone(ConsoleInput.readString("phone", false, row.getPhone(), Validation::phone));
        row.setLeadDays(ConsoleInput.readShort("lead days", true, row.getLeadDays()));
        return row;
    }

    private void printVendors(List<Vendor> rows) {
        TablePrinter.print(
                new String[] {"vendor_id", "name", "sector", "contact_person", "phone", "lead_days"},
                rows,
                r -> new Object[] {r.getVendorId(), r.getName(), r.getSector(), r.getContactPerson(), r.getPhone(), r.getLeadDays()});
    }

    public void itemMenu() {
        CrudMenu.create("Items", itemDao, this::printItems,
                        () -> ConsoleInput.readLong("item id", true, null),
                        Item::new, this::readItem)
                .add("Find by item code", () -> MenuSupport.showOne(itemDao.findByItemCode(ConsoleInput.readString("item code", true, null)), this::printItems))
                .add("Low stock items", () -> printItems(itemDao.findLowStock()))
                .add("Add / remove central quantity", () -> MenuSupport.showChanged(itemDao.adjustCentralQty(ConsoleInput.readLong("item id", true, null), ConsoleInput.readInt("delta", true, null))))
                .show();
    }

    private Item readItem(Item row) {
        row.setName(ConsoleInput.readString("name", true, row.getName()));
        row.setCategory(ConsoleInput.readEnum("category", true, row.getCategory(), Sector.class));
        row.setUnit(ConsoleInput.readEnum("unit", true, row.getUnit(), Unit.class));
        row.setCentralQty(ConsoleInput.readInt("central qty", false, row.getCentralQty()));
        row.setMinThreshold(ConsoleInput.readInt("min threshold", true, row.getMinThreshold()));
        row.setFloorParLevel(ConsoleInput.readInt("floor par level", true, row.getFloorParLevel()));
        return row;
    }

    private void printItems(List<Item> rows) {
        TablePrinter.print(
                new String[] {"item_id", "item_code", "name", "category", "unit", "central_qty", "min_threshold", "floor_par_level"},
                rows,
                r -> new Object[] {r.getItemId(), r.getItemCode(), r.getName(), r.getCategory(), r.getUnit(), r.getCentralQty(), r.getMinThreshold(), r.getFloorParLevel()});
    }

    public void floorStockMenu() {
        new Menu("Floor Stock")
                .add("List all", () -> printFloorStock(floorStockDao.findAll()))
                .add("Find by id", () -> MenuSupport.showOne(floorStockDao.findById(
                        ConsoleInput.readLong("item id", true, null),
                        ConsoleInput.readShort("floor no", true, null)), this::printFloorStock))
                .add("Add", () -> printFloorStock(List.of(floorStockDao.insert(readFloorStock(new FloorStock(), true)))))
                .add("Update", this::updateFloorStock)
                .add("Delete", () -> MenuSupport.showChanged(floorStockDao.deleteById(
                        ConsoleInput.readLong("item id", true, null),
                        ConsoleInput.readShort("floor no", true, null))))
                .add("Count", () -> MenuSupport.showCount(floorStockDao.count()))
                .add("Find by floor", () -> printFloorStock(floorStockDao.findByFloor(ConsoleInput.readShort("floor no", true, null))))
                .add("Find by item", () -> printFloorStock(floorStockDao.findByItem(ConsoleInput.readLong("item id", true, null))))
                .add("Set quantity", () -> MenuSupport.showChanged(floorStockDao.updateQty(
                        ConsoleInput.readLong("item id", true, null),
                        ConsoleInput.readShort("floor no", true, null),
                        ConsoleInput.readInt("qty", true, null))))
                .show();
    }

    private void updateFloorStock() {
        Long itemId = ConsoleInput.readLong("item id", true, null);
        Short floorNo = ConsoleInput.readShort("floor no", true, null);
        floorStockDao.findById(itemId, floorNo).ifPresentOrElse(
                row -> MenuSupport.showChanged(floorStockDao.update(readFloorStock(row, false))),
                MenuSupport::notFound);
    }

    private FloorStock readFloorStock(FloorStock row, boolean isNew) {
        if (isNew) {
            row.setItemId(ConsoleInput.readLong("item id", true, row.getItemId()));
        }
        if (isNew) {
            row.setFloorNo(ConsoleInput.readShort("floor no", true, row.getFloorNo()));
        }
        row.setQty(ConsoleInput.readInt("qty", false, row.getQty()));
        return row;
    }

    private void printFloorStock(List<FloorStock> rows) {
        TablePrinter.print(
                new String[] {"item_id", "floor_no", "qty"},
                rows,
                r -> new Object[] {r.getItemId(), r.getFloorNo(), r.getQty()});
    }

    /** A Floor Supervisor sends requests. The Inventory Manager decides on them. */
    public void internalRequestMenu(Session session) {
        Menu menu = new Menu("Inventory Requests");
        if (session.role() == Role.FLOOR_SUPERVISOR) {
            menu.add("New request for a floor", () -> newRequest(session));
        }
        if (session.role() == Role.INVENTORY_MANAGER) {
            menu.add("Accept a request", () -> acceptRequest(session));
            menu.add("Reject a request", () -> rejectRequest(session));
        }
        menu.add("Pending requests", () -> printInternalRequests(internalRequestDao.findPending()))
                .add("List all", () -> printInternalRequests(internalRequestDao.findAll()))
                .add("Find by floor", () -> printInternalRequests(internalRequestDao.findByFloor(ConsoleInput.readShort("floor no", true, null))))
                .show();
    }

    private void newRequest(Session session) {
        Long itemId = ConsoleInput.readLong("item id", true, null);
        Integer qty = ConsoleInput.readInt("qty requested", true, null, Validation::quantity);
        Short floorNo = ConsoleInput.readShort("floor no", true, null);
        String reason = ConsoleInput.readString("reason", false, null);

        InternalRequest request = inventoryRequestBO.request(itemId, qty, floorNo, reason, session.userId());

        System.out.println("Request " + request.getRequestCode() + " saved. The Inventory Manager can accept it now.");
    }

    private void acceptRequest(Session session) {
        Long requestId = ConsoleInput.readLong("request id", true, null);
        Integer qtyApproved = ConsoleInput.readInt("qty approved", true, null, Validation::quantity);

        Task delivery = inventoryRequestBO.accept(requestId, qtyApproved, session.userId());

        System.out.println("Accepted. The stock is moved to the floor. Delivery task " + delivery.getTaskCode() + " created"
                + (delivery.getAssignedEmployeeId() == null ? ", but no employee is free yet (Pending)." : " for employee id " + delivery.getAssignedEmployeeId() + "."));
    }

    private void rejectRequest(Session session) {
        inventoryRequestBO.reject(ConsoleInput.readLong("request id", true, null), session.userId());
        System.out.println("Request rejected.");
    }

    private void printInternalRequests(List<InternalRequest> rows) {
        TablePrinter.print(
                new String[] {"request_id", "request_code", "item_id", "qty_requested", "floor_no", "reason", "inspection_id", "requested_by", "requested_at", "decision", "qty_approved", "decided_by", "decided_at", "delivery_task_id"},
                rows,
                r -> new Object[] {r.getRequestId(), r.getRequestCode(), r.getItemId(), r.getQtyRequested(), r.getFloorNo(), r.getReason(), r.getInspectionId(), r.getRequestedBy(), r.getRequestedAt(), r.getDecision(), r.getQtyApproved(), r.getDecidedBy(), r.getDecidedAt(), r.getDeliveryTaskId()});
    }

    public void vendorOrderMenu() {
        CrudMenu.create("Vendor Orders", vendorOrderDao, this::printVendorOrders,
                        () -> ConsoleInput.readLong("order id", true, null),
                        VendorOrder::new, this::readVendorOrder)
                .add("Find by vendor", () -> printVendorOrders(vendorOrderDao.findByVendor(ConsoleInput.readLong("vendor id", true, null))))
                .add("Find by item", () -> printVendorOrders(vendorOrderDao.findByItem(ConsoleInput.readLong("item id", true, null))))
                .add("Mark vendor assigned", () -> MenuSupport.showChanged(vendorOrderDao.markVendorAssigned(ConsoleInput.readLong("order id", true, null))))
                .add("Mark processing", () -> MenuSupport.showChanged(vendorOrderDao.markProcessing(ConsoleInput.readLong("order id", true, null))))
                .add("Mark delivered", () -> MenuSupport.showChanged(vendorOrderDao.markDelivered(ConsoleInput.readLong("order id", true, null), ConsoleInput.readInt("qty received", true, null))))
                .show();
    }

    private VendorOrder readVendorOrder(VendorOrder row) {
        row.setItemId(ConsoleInput.readLong("item id", true, row.getItemId()));
        row.setVendorId(ConsoleInput.readLong("vendor id", true, row.getVendorId()));
        row.setOrderType(ConsoleInput.readEnum("order type", true, row.getOrderType(), OrderType.class));
        row.setQtyOrdered(ConsoleInput.readInt("qty ordered", true, row.getQtyOrdered(), Validation::quantity));
        if (row.getOrderId() != null) {
            row.setQtyReceived(ConsoleInput.readInt("qty received", false, row.getQtyReceived()));
        }
        row.setCreatedBy(ConsoleInput.readLong("created by", false, row.getCreatedBy()));
        if (row.getOrderId() != null) {
            row.setVendorAssignedAt(ConsoleInput.readTimestamp("vendor assigned at", false, row.getVendorAssignedAt()));
        }
        if (row.getOrderId() != null) {
            row.setProcessingAt(ConsoleInput.readTimestamp("processing at", false, row.getProcessingAt()));
        }
        if (row.getOrderId() != null) {
            row.setDeliveredAt(ConsoleInput.readTimestamp("delivered at", false, row.getDeliveredAt()));
        }
        return row;
    }

    private void printVendorOrders(List<VendorOrder> rows) {
        TablePrinter.print(
                new String[] {"order_id", "order_code", "item_id", "vendor_id", "order_type", "qty_ordered", "qty_received", "created_by", "created_at", "vendor_assigned_at", "processing_at", "delivered_at"},
                rows,
                r -> new Object[] {r.getOrderId(), r.getOrderCode(), r.getItemId(), r.getVendorId(), r.getOrderType(), r.getQtyOrdered(), r.getQtyReceived(), r.getCreatedBy(), r.getCreatedAt(), r.getVendorAssignedAt(), r.getProcessingAt(), r.getDeliveredAt()});
    }
}
