/*
 * Copyright 2022 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.spreadsheet.expression.function;

import walkingkooka.Either;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.reflect.StaticHelper;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.value.HasSpreadsheetErrorKind;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.text.cursor.TextCursor;
import walkingkooka.text.cursor.TextCursors;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.ExpressionNumber;

import java.time.temporal.Temporal;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;

/**
 * Factory that analyzes the predicate or condition parameter for functions such as countif and sumifs.
 */
final class SpreadsheetExpressionFunctionNumberIfPredicate implements StaticHelper {

    /**
     * If the value is text is maybe criteria and it starts with an operator then a binary expression is constructed,
     * otherwise the value will be the RHS of an equals expression.
     */
    static Predicate<Object> with(final Object value,
                                  final SpreadsheetExpressionEvaluationContext context) {
        return isNullOrMissingCell(value) ?
            SpreadsheetExpressionFunctionNumberIfPredicate::isNullOrMissingCell :
            context.isText(value) ?
                analyzeExpression(
                    context.convertOrFail(value, String.class),
                    context
                ) :
                equalsValue(value, context);
    }

    /**
     * First tests if the {@link String} begins with one of the operators and then parses the remainder as an
     * {@link Expression}.
     */
    private static Predicate<Object> analyzeExpression(final String value,
                                                       final SpreadsheetExpressionEvaluationContext context) {
        return value.startsWith("<>") ?
            notEqualsExpression(
                value.substring(2),
                context
            ) :
            value.startsWith("<=") ?
                lessThanEquals(
                    value.substring(2),
                    context
                ) :
                value.startsWith("<") ?
                    lessThan(
                        value.substring(1),
                        context
                    ) :
                    value.startsWith(">=") ?
                        greaterThanEquals(
                            value.substring(2),
                            context
                        ) :
                        value.startsWith(">") ?
                            greaterThan(
                                value.substring(1),
                                context
                            ) :
                            value.startsWith("=") ?
                                equalsExpression(
                                    value.substring(1),
                                    context
                                ) :
                                value.isEmpty() ?
                                    (v) -> isNullOrEmptyString(v, context) :
                                    equalsString(value, context);
    }

    private static Predicate<Object> notEqualsExpression(final String value,
                                                         final SpreadsheetExpressionEvaluationContext context) {
        return value.isEmpty() ?
            (v) -> !isSpreadsheetError(v) && !isNullOrEmptyString(v, context) :
            criteriaFilter(
                value,
                Expression::notEquals,
                true,
                false,
                context
            );
    }

    private static Predicate<Object> lessThanEquals(final String value,
                                                    final SpreadsheetExpressionEvaluationContext context) {
        return criteriaFilter(
            value,
            Expression::lessThanEquals,
            false,
            false,
            context
        );
    }

    private static Predicate<Object> lessThan(final String value,
                                              final SpreadsheetExpressionEvaluationContext context) {
        return criteriaFilter(
            value,
            Expression::lessThan,
            false,
            false,
            context
        );
    }

    private static Predicate<Object> greaterThanEquals(final String value,
                                                       final SpreadsheetExpressionEvaluationContext context) {
        return criteriaFilter(
            value,
            Expression::greaterThanEquals,
            false,
            false,
            context
        );
    }

    private static Predicate<Object> greaterThan(final String value,
                                                 final SpreadsheetExpressionEvaluationContext context) {
        return criteriaFilter(
            value,
            Expression::greaterThan,
            false,
            false,
            context
        );
    }

    private static Predicate<Object> equalsExpression(final String value,
                                                      final SpreadsheetExpressionEvaluationContext context) {
        return value.isEmpty() ?
            (v) -> isNullOrEmptyString(v, context) :
            criteriaFilter(
                value,
                Expression::equalsExpression,
                false,
                true,
                context
            );
    }

    private static Predicate<Object> criteriaFilter(final String value,
                                                    final BiFunction<Expression, Expression, Expression> condition,
                                                    final boolean isNotEquals,
                                                    final boolean isEquals,
                                                    final SpreadsheetExpressionEvaluationContext context) {
        final Object rhsValue = parseCriteriaValue(
            value,
            context
        );

        final Predicate<Object> predicate;

        if (rhsValue instanceof Number) {
            predicate = (v) -> compareNumber(
                v,
                rhsValue,
                condition,
                isNotEquals,
                context
            );
        } else if (context.isText(rhsValue)) {
            final String rhsText = context.convertOrFail(rhsValue, String.class);
            if (isEquals) {
                predicate = equalsString(rhsText, context);
            } else if (isNotEquals) {
                final Predicate<Object> equalsPredicate = equalsString(rhsText, context);
                predicate = (v) -> !isSpreadsheetError(v) && !equalsPredicate.test(v);
            } else {
                predicate = (v) -> !isNullOrMissingCell(v) &&
                    !isSpreadsheetError(v) &&
                    context.isText(v) &&
                    Boolean.TRUE.equals(
                        context.evaluateExpression(
                            condition.apply(
                                Expression.value(v),
                                Expression.value(rhsText)
                            )
                        )
                    );
            }
        } else if (rhsValue instanceof Boolean) {
            predicate = (v) -> {
                if (isNullOrMissingCell(v)) {
                    return isNotEquals;
                }
                if (isSpreadsheetError(v)) {
                    return false;
                }
                if (v instanceof Boolean) {
                    return Boolean.TRUE.equals(
                        context.evaluateExpression(
                            condition.apply(
                                Expression.value(v),
                                Expression.value(rhsValue)
                            )
                        )
                    );
                }
                return isNotEquals;
            };
        } else {
            predicate = (v) -> {
                if (isNullOrMissingCell(v)) {
                    return isNotEquals;
                }
                if (isSpreadsheetError(v)) {
                    return false;
                }
                final Object evaluated = context.evaluateExpression(
                    condition.apply(
                        Expression.value(v),
                        Expression.value(rhsValue)
                    )
                );
                return evaluated instanceof Boolean ?
                    (Boolean) evaluated :
                    isNotEquals;
            };
        }

        return predicate;
    }

    private static Object parseCriteriaValue(final String value,
                                             final SpreadsheetExpressionEvaluationContext context) {
        Object rhsValue = value;
        final String trimmed = value.trim();

        if (!trimmed.isEmpty()) {
            try {
                final TextCursor cursor = TextCursors.charSequence(trimmed);
                final Optional<Expression> maybeExpression = context.parseExpression(cursor)
                    .toExpression(context);
                if (cursor.isEmpty() && maybeExpression.isPresent()) {
                    final Object evaluated = context.evaluateExpression(
                        maybeExpression.get()
                    );
                    if (null != evaluated && !isSpreadsheetError(evaluated)) {
                        rhsValue = evaluated;
                    }
                }
            } catch (final RuntimeException ignore) {
                // Treat unparseable RHS (such as text or wildcard patterns) as plain text.
            }
        }

        return rhsValue;
    }

    private static boolean compareNumber(final Object value,
                                         final Object rhsNumber,
                                         final BiFunction<Expression, Expression, Expression> condition,
                                         final boolean isNotEquals,
                                         final SpreadsheetExpressionEvaluationContext context) {
        if (isNullOrMissingCell(value)) {
            return isNotEquals;
        }
        if (isSpreadsheetError(value)) {
            return false;
        }
        if (value instanceof Boolean) {
            return isNotEquals;
        }

        final Object lhsNumber;
        if (value instanceof Number) {
            lhsNumber = value;
        } else if (value instanceof Temporal) {
            final Either<ExpressionNumber, String> maybeNumber = context.convert(
                value,
                ExpressionNumber.class
            );
            lhsNumber = maybeNumber.isLeft() ?
                maybeNumber.leftValue() :
                value;
        } else if (value instanceof CurrencyValue || context.isText(value)) {
            final Either<ExpressionNumber, String> maybeNumber = context.convert(
                value,
                ExpressionNumber.class
            );
            if (maybeNumber.isRight()) {
                return isNotEquals;
            }
            lhsNumber = maybeNumber.leftValue();
        } else {
            return isNotEquals;
        }

        return Boolean.TRUE.equals(
            context.evaluateExpression(
                condition.apply(
                    Expression.value(lhsNumber),
                    Expression.value(rhsNumber)
                )
            )
        );
    }

    /**
     * Creates a {@link Predicate} which will accept the value and testing that using the glob pattern {@link String} value.
     */
    private static Predicate<Object> equalsString(final String expression,
                                                  final SpreadsheetExpressionEvaluationContext context) {
        final Predicate<CharSequence> glob = context.stringEqualsCaseSensitivity()
            .globPattern(expression);

        return (v) -> {
            if (isNullOrMissingCell(v) || isSpreadsheetError(v)) {
                return false;
            }
            final Either<String, String> maybeText = context.convert(
                context.evaluateExpression(
                    Expression.value(v)
                ),
                String.class
            );
            return maybeText.isLeft() && glob.test(maybeText.leftValue());
        };
    }

    private static Predicate<Object> equalsValue(final Object value,
                                                 final SpreadsheetExpressionEvaluationContext context) {
        if (value instanceof Number) {
            return (v) -> compareNumber(
                v,
                value,
                Expression::equalsExpression,
                false,
                context
            );
        }
        if (value instanceof Boolean) {
            return (v) -> v instanceof Boolean && value.equals(v);
        }
        if (value instanceof HasSpreadsheetErrorKind) {
            return (v) -> v instanceof HasSpreadsheetErrorKind &&
                ((HasSpreadsheetErrorKind) value).spreadsheetErrorKind() ==
                    ((HasSpreadsheetErrorKind) v).spreadsheetErrorKind();
        }
        return (v) -> !isNullOrMissingCell(v) &&
            !isSpreadsheetError(v) &&
            Boolean.TRUE.equals(
                context.evaluateExpression(
                    Expression.equalsExpression(
                        Expression.value(v),
                        Expression.value(value)
                    )
                )
            );
    }

    private static boolean isNullOrEmptyString(final Object value,
                                               final SpreadsheetExpressionEvaluationContext context) {
        if (isNullOrMissingCell(value)) {
            return true;
        }
        if (context.isText(value)) {
            final Either<String, String> maybeText = context.convert(value, String.class);
            return maybeText.isLeft() && maybeText.leftValue().isEmpty();
        }
        return false;
    }

    private static boolean isNullOrMissingCell(final Object value) {
        return null == value ||
            (value instanceof SpreadsheetError && ((SpreadsheetError) value).isMissingCell());
    }

    private static boolean isSpreadsheetError(final Object value) {
        return value instanceof HasSpreadsheetErrorKind && !isNullOrMissingCell(value);
    }
}
