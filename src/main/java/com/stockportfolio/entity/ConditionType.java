package com.stockportfolio.entity;

public enum ConditionType {
    GREATER_THAN_EQUAL,  // Triggers when stock price >= targetPrice
    LESS_THAN_EQUAL,     // Triggers when stock price <= targetPrice
    PERCENTAGE_INCREASE, // Triggers when price increases by X% from reference/previous close
    PERCENTAGE_DECREASE  // Triggers when price drops by X% from reference/previous close
}
