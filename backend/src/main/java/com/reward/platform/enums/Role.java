package com.reward.platform.enums;

public enum Role {
    ADMIN,     // full access — can create users, issue/deduct points, manage catalog
    OPERATOR,  // can issue/deduct points, redeem vouchers, view catalog
    VIEWER     // read-only — balance and transaction queries only
}
