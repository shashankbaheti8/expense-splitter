package com.shashank.expense_splitter.repository;

import java.math.BigDecimal;

public interface GroupTotal {

    Long getGroupId();

    BigDecimal getTotal();
}
