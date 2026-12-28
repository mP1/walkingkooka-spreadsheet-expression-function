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

import org.junit.jupiter.api.Test;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.spreadsheet.expression.FakeSpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.SpreadsheetErrorException;
import walkingkooka.spreadsheet.value.SpreadsheetErrorKind;
import walkingkooka.tree.expression.ExpressionReference;
import walkingkooka.tree.expression.function.InvalidExpressionFunctionParameterCountException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetExpressionFunctionNumberIfsTest extends SpreadsheetExpressionFunctionNumberTestCase<SpreadsheetExpressionFunctionNumberIfs>
    implements ToStringTesting {

    // parameters.......................................................................................................

    @Test
    public void testParametersZero() {
        this.parametersAndCheck(
            0,
            "values",
            "criteria-range-1",
            "criteria-1"
        );
    }

    @Test
    public void testParametersThree() {
        this.parametersAndCheck(
            3,
            "values",
            "criteria-range-1",
            "criteria-1"
        );
    }

    @Test
    public void testParametersFour() {
        this.parametersAndCheck(
            4,
            "values",
            "criteria-range-1",
            "criteria-1",
            "criteria-range-2",
            "criteria-2"
        );
    }

    @Test
    public void testParametersFive() {
        this.parametersAndCheck(
            5,
            "values",
            "criteria-range-1",
            "criteria-1",
            "criteria-range-2",
            "criteria-2"
        );
    }

    private void parametersAndCheck(final int count,
                                    final String... expectedNames) {
        this.checkEquals(
            Arrays.asList(expectedNames),
            this.createBiFunction()
                .parameters(count)
                .stream()
                .map(p -> p.name().value())
                .collect(Collectors.toList())
        );
    }

    // parameter count failures.........................................................................................

    @Test
    public void testZeroParametersFails() {
        this.invalidParameterCountFails(
            Lists.empty(),
            "sumIfs: Missing parameter(s): values, criteria-range-1, criteria-1"
        );
    }

    @Test
    public void testOneParameterFails() {
        this.invalidParameterCountFails(
            Lists.of(1),
            "sumIfs: Missing parameter(s): criteria-range-1, criteria-1"
        );
    }

    @Test
    public void testTwoParametersFails() {
        this.invalidParameterCountFails(
            Lists.of(1, 2),
            "sumIfs: Missing parameter(s): criteria-1"
        );
    }

    @Test
    public void testFourParametersFails() {
        this.invalidParameterCountFails(
            Lists.of(1, 2, 3, 4),
            "sumIfs: Missing parameter(s): criteria-2"
        );
    }

    @Test
    public void testSixParametersFails() {
        this.invalidParameterCountFails(
            Lists.of(1, 2, 3, 4, 5, 6),
            "sumIfs: Missing parameter(s): criteria-3"
        );
    }

    private void invalidParameterCountFails(final List<Object> parameters,
                                            final String expectedMessage) {
        final InvalidExpressionFunctionParameterCountException thrown = assertThrows(
            InvalidExpressionFunctionParameterCountException.class,
            () -> this.createBiFunction()
                .apply(
                    parameters,
                    this.createContext()
                )
        );
        this.checkEquals(
            expectedMessage,
            thrown.getMessage(),
            "message"
        );
    }

    // range size / shape mismatch failures.............................................................................

    @Test
    public void testRangeLengthMismatchFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createBiFunction()
                .apply(
                    Lists.of(
                        this.prepareList(Lists.of(10, 20, 30)),
                        this.prepareList(Lists.of("a", "b")),
                        "a"
                    ),
                    this.createContext()
                )
        );
        this.checkEquals(
            "Criteria range 1 length 2 != 3",
            thrown.getMessage(),
            "message"
        );
    }

    @Test
    public void testSecondCriteriaRangeLengthMismatchFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createBiFunction()
                .apply(
                    Lists.of(
                        this.prepareList(Lists.of(10, 20, 30)),
                        this.prepareList(Lists.of("a", "b", "a")),
                        "a",
                        this.prepareList(Lists.of(1, 2)),
                        ">0"
                    ),
                    this.createContext()
                )
        );
        this.checkEquals(
            "Criteria range 2 length 2 != 3",
            thrown.getMessage(),
            "message"
        );
    }

    @Test
    public void testScalarAndListSizeMismatchFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createBiFunction()
                .apply(
                    Lists.of(
                        EXPRESSION_NUMBER_KIND.create(10),
                        this.prepareList(Lists.of("a", "b")),
                        "a"
                    ),
                    this.createContext()
                )
        );
        this.checkEquals(
            "Criteria range 1 length 2 != 1",
            thrown.getMessage(),
            "message"
        );
    }

    @Test
    public void testCellRangeShapeMismatchFails() {
        this.cellRangeShapeMismatchFails(
            "A1:B3",
            "C1:E2",
            "Criteria range 1 shape 3x2 != 2x3"
        );
    }

    @Test
    public void testCellRangeRowVsColumnShapeMismatchFails() {
        this.cellRangeShapeMismatchFails(
            "A1:A3",
            "B1:D1",
            "Criteria range 1 shape 3x1 != 1x3"
        );
    }

    private void cellRangeShapeMismatchFails(final String sumRange,
                                             final String criteriaRange,
                                             final String expectedMessage) {
        final SpreadsheetExpressionEvaluationContext context = new FakeSpreadsheetExpressionEvaluationContext() {
            @Override
            public Optional<Optional<Object>> reference(final ExpressionReference reference) {
                if (reference instanceof SpreadsheetCellRangeReference) {
                    final SpreadsheetCellRangeReference range = (SpreadsheetCellRangeReference) reference;
                    final List<Object> values = Lists.array();
                    for (int i = 0; i < range.width() * range.height(); i++) {
                        values.add(EXPRESSION_NUMBER_KIND.one());
                    }
                    return Optional.of(
                        Optional.of(values)
                    );
                }
                return Optional.empty();
            }
        };

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createBiFunction()
                .apply(
                    Lists.of(
                        SpreadsheetSelection.parseCellRange(sumRange),
                        SpreadsheetSelection.parseCellRange(criteriaRange),
                        ">0"
                    ),
                    context
                )
        );
        this.checkEquals(
            expectedMessage,
            thrown.getMessage(),
            "message"
        );
    }

    // sumIfs...........................................................................................................

    @Test
    public void testSumIfsScalarMatched() {
        this.sumIfsAndCheck(
            Lists.of(
                100,
                "apple",
                "apple"
            ),
            100
        );
    }

    @Test
    public void testSumIfsScalarNotMatched() {
        this.sumIfsAndCheck(
            Lists.of(
                100,
                "apple",
                "orange"
            ),
            0
        );
    }

    @Test
    public void testSumIfsEmptyLists() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.empty(),
                Lists.empty(),
                "apple"
            ),
            0
        );
    }

    @Test
    public void testSumIfsSingleCriteriaNumeric() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Lists.of(1, 2, 1, 3),
                1
            ),
            10 + 30
        );
    }

    @Test
    public void testSumIfsSingleCriteriaComparisonExpression() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Lists.of(5, 100, 90, 200),
                "> 80 + 10"
            ),
            20 + 40
        );
    }

    @Test
    public void testSumIfsSingleCriteriaCaseInsensitiveText() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Lists.of("Apple", "banana", "APPLE", "pear"),
                "apple"
            ),
            10 + 30
        );
    }

    @Test
    public void testSumIfsSingleCriteriaWildcardStar() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Lists.of("apple", "apricot", "banana", "AVOCADO"),
                "a*"
            ),
            10 + 20 + 40
        );
    }

    @Test
    public void testSumIfsSingleCriteriaWildcardQuestionMark() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Lists.of("cat", "cot", "cart", "cut"),
                "c?t"
            ),
            10 + 20 + 40
        );
    }

    @Test
    public void testSumIfsNoMatchReturnsZero() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30),
                Lists.of("a", "b", "c"),
                "z"
            ),
            0
        );
    }

    @Test
    public void testSumIfsMultipleCriteriaTwoPairs() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(100, 200, 300, 400, 500),
                Lists.of("red", "blue", "red", "red", "blue"),
                "red",
                Lists.of(5, 20, 15, 30, 25),
                ">=15"
            ),
            300 + 400
        );
    }

    @Test
    public void testSumIfsMultipleCriteriaThreePairs() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40, 50, 60),
                Lists.of("east", "east", "west", "east", "east", "east"),
                "east",
                Lists.of("apple", "apple", "apple", "orange", "apple", "apple"),
                "<>orange",
                Lists.of(100, 200, 300, 400, 50, 250),
                ">100"
            ),
            20 + 60
        );
    }

    @Test
    public void testSumIfsIgnoresNonNumericAndNullInSumRange() {
        this.sumIfsAndCheck(
            Lists.of(
                Arrays.asList(10, "hello", null, Boolean.TRUE, 25),
                Lists.of("x", "x", "x", "x", "x"),
                "x"
            ),
            10 + 25
        );
    }

    @Test
    public void testSumIfsHandlesNullAndNonNumericInCriteriaRange() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40, 50),
                Arrays.asList(null, "text", 5, 15, 25),
                ">10"
            ),
            40 + 50
        );
    }

    @Test
    public void testSumIfsEmptyCriteriaMatchesBlank() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Arrays.asList(null, "", "a", 0),
                ""
            ),
            10 + 20
        );
    }

    @Test
    public void testSumIfsNotEmptyCriteriaMatchesNonBlank() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(10, 20, 30, 40),
                Arrays.asList(null, "", "a", 0),
                "<>"
            ),
            30 + 40
        );
    }

    @Test
    public void testSumIfsErrorInUnmatchedSumRangeIgnored() {
        this.sumIfsAndCheck(
            Lists.of(
                Lists.of(
                    10,
                    SpreadsheetErrorKind.DIV0.setMessage("Division by zero"),
                    30
                ),
                Lists.of("a", "b", "a"),
                "a"
            ),
            10 + 30
        );
    }

    @Test
    public void testSumIfsErrorInMatchedSumRangeThrows() {
        final SpreadsheetErrorException thrown = assertThrows(
            SpreadsheetErrorException.class,
            () -> this.createBiFunction()
                .apply(
                    Lists.of(
                        this.prepareList(
                            Lists.of(
                                10,
                                SpreadsheetErrorKind.DIV0.setMessage("Division by zero"),
                                30
                            )
                        ),
                        this.prepareList(Lists.of("a", "a", "b")),
                        "a"
                    ),
                    this.createContext()
                )
        );
        this.checkEquals(
            SpreadsheetErrorKind.DIV0,
            thrown.spreadsheetError().kind(),
            "error kind"
        );
    }

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createBiFunction(),
            "sumIfs"
        );
    }

    // helpers..........................................................................................................

    private void sumIfsAndCheck(final List<Object> parameters,
                                final Number expected) {
        this.applyAndCheck(
            SpreadsheetExpressionFunctionNumberIfs.sumIfs(),
            parameters.stream()
                .map(p -> p instanceof List ?
                    this.prepareList((List<?>) p) :
                    this.wrapIfNumber(p)
                )
                .collect(Collectors.toList()),
            this.createContext(),
            EXPRESSION_NUMBER_KIND.create(expected)
        );
    }

    private List<Object> prepareList(final List<?> list) {
        return list.stream()
            .map(this::wrapIfNumber)
            .collect(Collectors.toList());
    }

    private Object wrapIfNumber(final Object value) {
        return value instanceof Number ?
            EXPRESSION_NUMBER_KIND.create((Number) value) :
            value;
    }

    @Override
    public SpreadsheetExpressionFunctionNumberIfs createBiFunction() {
        return SpreadsheetExpressionFunctionNumberIfs.sumIfs();
    }

    @Override
    public int minimumParameterCount() {
        return 3;
    }

    @Override
    public SpreadsheetExpressionEvaluationContext createContext() {
        return this.createContext0();
    }

    @Override
    public Class<SpreadsheetExpressionFunctionNumberIfs> type() {
        return SpreadsheetExpressionFunctionNumberIfs.class;
    }
}
