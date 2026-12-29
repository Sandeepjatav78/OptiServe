package com.optiserve.inventory.bo.impl;

import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.inventory.dao.FloorStockDao;
import com.optiserve.inventory.dao.InternalRequestDao;
import com.optiserve.inventory.dao.ItemDao;
import com.optiserve.inventory.entity.Decision;
import com.optiserve.inventory.entity.FloorStock;
import com.optiserve.inventory.entity.InternalRequest;
import com.optiserve.inventory.entity.Item;
import com.optiserve.support.NoTransaction;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InventoryRequestBOImplTest {

    private final InternalRequestDao internalRequestDao = mock(InternalRequestDao.class);
    private final ItemDao itemDao = mock(ItemDao.class);
    private final FloorStockDao floorStockDao = mock(FloorStockDao.class);
    private final InventoryRequestBOImpl inventoryBO = new InventoryRequestBOImpl(
            new NoTransaction(), internalRequestDao, itemDao, floorStockDao);

    private InternalRequest pendingRequest(int qtyRequested) {
        InternalRequest request = new InternalRequest();
        request.setRequestId(20L);
        request.setRequestCode("IR-1020");
        request.setItemId(6L);
        request.setFloorNo((short) 3);
        request.setQtyRequested(qtyRequested);
        when(internalRequestDao.findById(20L)).thenReturn(Optional.of(request));
        return request;
    }

    private void centralStoreHas(int qty) {
        Item item = new Item();
        item.setItemId(6L);
        item.setName("Bath Towel");
        item.setCentralQty(qty);
        when(itemDao.findById(6L)).thenReturn(Optional.of(item));
    }

    @Test
    void acceptMovesTheStockFromTheStoreToTheFloorWithoutADeliveryTask() {
        pendingRequest(10);
        centralStoreHas(50);
        FloorStock onFloor = new FloorStock();
        onFloor.setQty(4);
        when(floorStockDao.findById(6L, (short) 3)).thenReturn(Optional.of(onFloor));

        InternalRequest result = inventoryBO.accept(20L, 8, 9L);

        assertEquals("IR-1020", result.getRequestCode());
        verify(itemDao).adjustCentralQty(6L, -8);
        verify(floorStockDao).updateQty(6L, (short) 3, 12);
        verify(internalRequestDao).accept(20L, 8, 9L);
        verify(internalRequestDao, never()).linkDeliveryTask(any(), any());
    }

    @Test
    void acceptCreatesTheFloorStockRowWhenTheFloorHasNone() {
        pendingRequest(10);
        centralStoreHas(50);
        when(floorStockDao.findById(6L, (short) 3)).thenReturn(Optional.empty());

        inventoryBO.accept(20L, 10, 9L);

        verify(floorStockDao).insert(any(FloorStock.class));
        verify(floorStockDao, never()).updateQty(any(), any(), anyInt());
    }

    @Test
    void acceptRefusesWhenTheCentralStoreHasTooLittle() {
        pendingRequest(10);
        centralStoreHas(5);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> inventoryBO.accept(20L, 8, 9L));

        assertEquals("Not enough stock of Bath Towel: the central store has 5, you want to give 8", e.getMessage());
        verify(itemDao, never()).adjustCentralQty(any(), anyInt());
        verify(internalRequestDao, never()).accept(any(), any(), any());
    }

    @Test
    void acceptRefusesAWrongQuantityOrADecidedRequest() {
        InternalRequest request = pendingRequest(10);
        assertThrows(BusinessRuleException.class, () -> inventoryBO.accept(20L, 0, 9L));
        assertThrows(BusinessRuleException.class, () -> inventoryBO.accept(20L, 11, 9L));

        request.setDecision(Decision.REJECTED);
        assertThrows(BusinessRuleException.class, () -> inventoryBO.accept(20L, 5, 9L));

        verify(internalRequestDao, never()).accept(any(), any(), any());
    }

    @Test
    void rejectOnlyWorksOnAPendingRequest() {
        InternalRequest request = pendingRequest(10);

        inventoryBO.reject(20L, 9L);
        verify(internalRequestDao).reject(20L, 9L);

        request.setDecision(Decision.ACCEPTED);
        assertThrows(BusinessRuleException.class, () -> inventoryBO.reject(20L, 9L));
    }

    @Test
    void requestNeedsAPositiveQuantityAFloorFromOneToFiveAndAKnownItem() {
        assertThrows(BusinessRuleException.class, () -> inventoryBO.request(6L, 0, (short) 3, null, 9L));
        assertThrows(BusinessRuleException.class, () -> inventoryBO.request(6L, 5, (short) 6, null, 9L));
        when(itemDao.findById(6L)).thenReturn(Optional.empty());
        assertThrows(BusinessRuleException.class, () -> inventoryBO.request(6L, 5, (short) 3, null, 9L));
        verify(internalRequestDao, never()).insert(any());
    }

    @Test
    void requestIsSavedWithTheUser() {
        centralStoreHas(50);
        when(internalRequestDao.insert(any())).thenAnswer(call -> call.getArgument(0));

        InternalRequest saved = inventoryBO.request(6L, 5, (short) 3, "Low on towels", 9L);

        assertEquals(5, saved.getQtyRequested());
        assertEquals(9L, saved.getRequestedBy());
    }
}
