package com.carrental.dto.request;

import java.time.LocalDate;
import java.util.List;

public record CreateRentalRequest(Long customerId, Long carId, LocalDate startDate,
                                  int days, List<Long> optionIds) {
}
