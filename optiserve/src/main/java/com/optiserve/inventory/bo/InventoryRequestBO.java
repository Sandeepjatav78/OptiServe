package com.optiserve.inventory.bo;

import com.optiserve.inventory.entity.InternalRequest;

/** Business rules of the stock requests that floors send to the central store. */
public interface InventoryRequestBO {

    /**
     * A floor asks for more of an item.
     *
     * @throws com.optiserve.common.exception.BusinessRuleException if the item is unknown, the quantity is not above zero,
     *         or the floor is not between 1 and 5
     */
    InternalRequest request(Long itemId, Integer qty, Short floorNo, String reason, Long userId);

    /**
     * Accepts a request: checks the central stock, takes the quantity out of it and adds it to the floor stock.
     * No delivery task is created: the stock moves to the floor directly when the request is accepted.
     *
     * @return the accepted request
     * @throws com.optiserve.common.exception.BusinessRuleException if the request is already decided,
     *         the quantity is not between 1 and the requested quantity, or the central store has too little stock
     */
    InternalRequest accept(Long requestId, Integer qtyApproved, Long userId);

    /** Rejects a request that is not decided yet. */
    void reject(Long requestId, Long userId);
}
