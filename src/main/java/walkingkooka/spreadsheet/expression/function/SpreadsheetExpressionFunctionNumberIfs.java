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

import walkingkooka.Cast;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelName;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.HasSpreadsheetError;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.tree.expression.ExpressionNumber;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.ExpressionFunctionParameter;
import walkingkooka.tree.expression.function.ExpressionFunctionParameterKind;
import walkingkooka.tree.expression.function.ExpressionFunctionParameterName;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A {@link SpreadsheetExpressionFunctionNumber} that wraps another function, using one or more pairs of criteria range
 * and criteria parameters to filter the first parameter which may be a value or a {@link List} of values from a range.
 * <br>
 * https://exceljet.net/excel-functions/excel-sumifs-function
 */
final class SpreadsheetExpressionFunctionNumberIfs extends SpreadsheetExpressionFunctionNumber {

    static SpreadsheetExpressionFunctionNumberIfs sumIfs() {
        return new SpreadsheetExpressionFunctionNumberIfs(
            "sumIfs",
            SpreadsheetExpressionFunctions.sum()
        );
    }

    private SpreadsheetExpressionFunctionNumberIfs(final String name,
                                                   final ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> function) {
        super(name);
        this.function = function;
    }

    @Override
    public ExpressionNumber apply(final List<Object> parameters,
                                  final SpreadsheetExpressionEvaluationContext context) {
        this.checkParameterCount(parameters);

        final RangeValues sumRange = rangeValues(
            VALUES.getOrFail(parameters, 0),
            context
        );
        final List<Object> sumValues = sumRange.values;
        final int size = sumValues.size();

        final int parameterCount = parameters.size();
        final int pairCount = (parameterCount - 1) / 2;

        final List<List<Object>> criteriaRanges = Lists.array();
        final List<Predicate<Object>> criteriaPredicates = Lists.array();

        for (int i = 0; i < pairCount; i++) {
            final int rangeIndex = 1 + (i * 2);
            final int criteriaIndex = rangeIndex + 1;

            final RangeValues criteriaRange = rangeValues(
                parameters.get(rangeIndex),
                context
            );
            sumRange.checkDimensions(
                criteriaRange,
                i + 1
            );

            criteriaRanges.add(criteriaRange.values);
            criteriaPredicates.add(
                SpreadsheetExpressionFunctionNumberIfPredicate.with(
                    parameters.get(criteriaIndex),
                    context
                )
            );
        }

        final List<Object> matched = Lists.array();

        for (int row = 0; row < size; row++) {
            boolean allMatched = true;

            for (int i = 0; i < pairCount; i++) {
                if (false == criteriaPredicates.get(i).test(criteriaRanges.get(i).get(row))) {
                    allMatched = false;
                    break;
                }
            }

            if (allMatched) {
                final Object sumValue = sumValues.get(row);
                if (null != sumValue) {
                    if (sumValue instanceof SpreadsheetError) {
                        final SpreadsheetError error = (SpreadsheetError) sumValue;
                        if (false == error.isMissingCell()) {
                            throw error.exception();
                        }
                    } else if (sumValue instanceof HasSpreadsheetError) {
                        final SpreadsheetError error = ((HasSpreadsheetError) sumValue).spreadsheetError();
                        if (false == error.isMissingCell()) {
                            throw error.exception();
                        }
                    } else if (sumValue instanceof Number || sumValue instanceof CurrencyValue) {
                        matched.add(sumValue);
                    }
                }
            }
        }

        final ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> function = this.function;

        return function.apply(
            context.prepareParameters(
                Cast.to(function),
                matched
            ),
            context
        );
    }

    private static RangeValues rangeValues(final Object raw,
                                           final SpreadsheetExpressionEvaluationContext context) {
        int width = -1;
        int height = -1;
        final boolean isLabel = raw instanceof SpreadsheetLabelName;

        Object selection = raw;
        if (isLabel) {
            final Optional<SpreadsheetSelection> resolved = context.resolveIfLabel(
                (SpreadsheetLabelName) selection
            );
            if (resolved.isPresent()) {
                selection = resolved.get();
            }
        }

        if (selection instanceof SpreadsheetCellRangeReference) {
            final SpreadsheetCellRangeReference range = (SpreadsheetCellRangeReference) selection;
            width = range.width();
            height = range.height();
        } else if (selection instanceof SpreadsheetCellReference) {
            width = 1;
            height = 1;
        }

        final Object resolvedValue = context.evaluateIfNecessary(raw);
        final List<Object> values = resolvedValue instanceof List ?
            Cast.to(resolvedValue) :
            Collections.singletonList(resolvedValue);

        if (isLabel && width > 0 && height > 0 && width * height != values.size()) {
            width = -1;
            height = -1;
        }

        return new RangeValues(
            values,
            width,
            height
        );
    }

    private final static class RangeValues {

        RangeValues(final List<Object> values,
                    final int width,
                    final int height) {
            this.values = values;
            this.width = width;
            this.height = height;
        }

        void checkDimensions(final RangeValues other,
                             final int pairIndex) {
            if (this.values.size() != other.values.size()) {
                throw new IllegalArgumentException(
                    "Criteria range " + pairIndex + " length " + other.values.size() + " != " + this.values.size()
                );
            }
            if (this.hasShape() && other.hasShape() && (this.width != other.width || this.height != other.height)) {
                throw new IllegalArgumentException(
                    "Criteria range " + pairIndex + " shape " + other.width + "x" + other.height + " != " + this.width + "x" + this.height
                );
            }
        }

        private boolean hasShape() {
            return this.width > 0 && this.height > 0;
        }

        final List<Object> values;
        final int width;
        final int height;
    }

    @Override
    public List<ExpressionFunctionParameter<?>> parameters(final int count) {
        return count <= 3 ?
            PARAMETERS :
            this.parameters0((count / 2) * 2 + 1);
    }

    private List<ExpressionFunctionParameter<?>> parameters0(final int count) {
        final ExpressionFunctionParameter<?>[] parameters = new ExpressionFunctionParameter<?>[count];
        parameters[0] = VALUES;

        int pairIndex = 1;
        for (int i = 1; i < count; i += 2) {
            parameters[i] = CRITERIA_RANGE.setName(
                ExpressionFunctionParameterName.with("criteria-range-" + pairIndex)
            );
            parameters[i + 1] = CRITERIA.setName(
                ExpressionFunctionParameterName.with("criteria-" + pairIndex)
            );
            pairIndex++;
        }

        return Lists.of(parameters);
    }

    private final static ExpressionFunctionParameter<Object> VALUES = ExpressionFunctionParameterName.with("values")
        .required(Object.class)
        .setKinds(
            Sets.of(ExpressionFunctionParameterKind.EVALUATE)
        );

    private final static ExpressionFunctionParameter<Object> CRITERIA_RANGE = ExpressionFunctionParameterName.with("criteria-range-1")
        .required(Object.class)
        .setKinds(
            Sets.of(ExpressionFunctionParameterKind.EVALUATE)
        );

    private final static ExpressionFunctionParameter<Object> CRITERIA = ExpressionFunctionParameterName.with("criteria-1")
        .required(Object.class)
        .setKinds(ExpressionFunctionParameterKind.EVALUATE_RESOLVE_REFERENCES);

    private final static List<ExpressionFunctionParameter<?>> PARAMETERS = Lists.of(
        VALUES,
        CRITERIA_RANGE,
        CRITERIA
    );

    private final ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> function;
}
