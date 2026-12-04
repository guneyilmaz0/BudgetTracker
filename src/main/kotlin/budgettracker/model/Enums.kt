package budgettracker.model

import kotlinx.serialization.Serializable

@Serializable
enum class TransactionType { INCOME, EXPENSE }

@Serializable
enum class Period { WEEKLY, MONTHLY }

@Serializable
enum class Language { TR, EN }

@Serializable
enum class BadgeType { GOAL_HUNTER, DISCIPLINED_BUDGETER, REGULAR_RECORDER }

enum class WarningLevel { NORMAL, YELLOW, RED }
