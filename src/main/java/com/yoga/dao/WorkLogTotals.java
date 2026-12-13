package com.yoga.dao;

import java.math.BigDecimal;

/** Tổng hợp phút và tiền công đã duyệt trong một kỳ lương. */
public record WorkLogTotals(int approvedMinutes, BigDecimal amount) {
}
