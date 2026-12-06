package com.carrental.mapper;

import com.carrental.dto.response.RentalResponse;
import com.carrental.service.RentalReceipt;
import org.springframework.stereotype.Component;

@Component
public class RentalMapper {

    public RentalResponse toResponse(RentalReceipt receipt) {
        return new RentalResponse(receipt.rentalId(), receipt.customerName(), receipt.carPlate(),
                receipt.carModel(), receipt.category(), receipt.startDate(), receipt.endDate(),
                receipt.days(), receipt.basePrice(), receipt.discount(), receipt.optionsPrice(),
                receipt.totalPrice(), receipt.deposit(), receipt.status(), receipt.options());
    }
}
