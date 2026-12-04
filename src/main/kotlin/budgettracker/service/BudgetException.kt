package budgettracker.service

import budgettracker.i18n.Strings

enum class ErrorCode {
    USERNAME_EMPTY,
    EMAIL_INVALID,
    EMAIL_TAKEN,
    PASSWORD_TOO_SHORT,
    PASSWORD_EMPTY,
    LOGIN_FAILED,
    ACCOUNT_LOCKED,
    AMOUNT_INVALID,
    AMOUNT_NOT_POSITIVE,
    CATEGORY_REQUIRED,
    CATEGORY_NAME_EMPTY,
    CATEGORY_EXISTS,
    GOAL_NAME_EMPTY,
    DATE_INVALID,
    NOT_FOUND,
    DATABASE_UNAVAILABLE,
}

class BudgetException(val code: ErrorCode) : RuntimeException(Strings.TR.error(code))
