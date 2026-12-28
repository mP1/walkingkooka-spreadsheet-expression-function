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
import walkingkooka.convert.Converters;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.locale.LocaleContexts;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.predicate.PredicateTesting;
import walkingkooka.spreadsheet.SpreadsheetContexts;
import walkingkooka.spreadsheet.engine.SpreadsheetMetadataMode;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextTesting;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContexts;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.FakeSpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReferenceLoaders;
import walkingkooka.spreadsheet.store.repo.FakeSpreadsheetStoreRepository;
import walkingkooka.tree.expression.ExpressionNumberKind;

import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;

public final class SpreadsheetExpressionFunctionNumberIfPredicateTest implements PredicateTesting,
    SpreadsheetEnvironmentContextTesting {

    @Test
    public void testEqualsNumber() {
        this.testTrue(
            123,
            123
        );
    }

    @Test
    public void testEqualsNumber2() {
        this.testFalse(
            123,
            4444
        );
    }

    @Test
    public void testEqualsEqualsSignString() {
        this.testTrue(
            123,
            "=123"
        );
    }

    // less than .......................................................................................................

    @Test
    public void testEqualsEqualsSignString2() {
        this.testFalse(
            123,
            "=456"
        );
    }

    @Test
    public void testLessThanString() {
        this.testTrue(
            123,
            "<456"
        );
    }

    @Test
    public void testLessThanString2() {
        this.testFalse(
            999,
            "<456"
        );
    }

    // less than equal..................................................................................................

    @Test
    public void testLessThanEqualsString() {
        this.testTrue(
            123,
            "<=456"
        );
    }

    @Test
    public void testLessThanEqualsString2() {
        this.testTrue(
            456,
            "<=456"
        );
    }

    @Test
    public void testLessThanEqualsString3() {
        this.testFalse(
            999,
            "<=456"
        );
    }

    // greater than....................................................................................................

    @Test
    public void testGreaterThanString() {
        this.testTrue(
            789,
            ">456"
        );
    }

    @Test
    public void testGreaterThanString2() {
        this.testFalse(
            456,
            ">456"
        );
    }

    @Test
    public void testGreaterThanString3() {
        this.testFalse(
            123,
            ">456"
        );
    }

    // greater than equal...............................................................................................

    @Test
    public void testGreaterThanEqualsString() {
        this.testTrue(
            789,
            ">=456"
        );
    }

    @Test
    public void testGreaterThanEqualsString2() {
        this.testTrue(
            456,
            ">=456"
        );
    }

    @Test
    public void testGreaterThanEqualsString3() {
        this.testFalse(
            22,
            ">=456"
        );
    }

    @Test
    public void testGreaterThanEqualsString4() {
        this.testTrue(
            123,
            ">=100+20+3"
        );
    }

    @Test
    public void testGreaterThanEqualsString5() {
        this.testFalse(
            123,
            ">=100+20+4"
        );
    }

    // not equals......................................................................................................

    @Test
    public void testNotEqualsString() {
        this.testTrue(
            789,
            "<>456"
        );
    }

    @Test
    public void testNotEqualsString2() {
        this.testFalse(
            456,
            "<>456"
        );
    }

    @Test
    public void testNotEqualExpression() {
        this.testFalse(
            456,
            "<>400+50+6"
        );
    }

    @Test
    public void testNotEqualExpression2() {
        this.testTrue(
            456,
            "<>400+50+6+1"
        );
    }

    // wildcards.......................................................................................................

    @Test
    public void testWildcard() {
        this.testTrue(
            123.5,
            "1?3.5"
        );
    }

    @Test
    public void testWildcard2() {
        this.testTrue(
            1234.5,
            "1*5"
        );
    }

    @Test
    public void testWildcard3() {
        this.testFalse(
            123.5,
            "x*"
        );
    }

    @Test
    public void testWildcardCaseInsensitive() {
        this.testTrue(
            "Apple",
            "a*"
        );
    }

    @Test
    public void testNotEqualsText() {
        this.testTrue(
            "orange",
            "<>apple"
        );
    }

    @Test
    public void testNotEqualsTextSame() {
        this.testFalse(
            "Apple",
            "<>apple"
        );
    }

    @Test
    public void testNotEqualsWildcard() {
        this.testFalse(
            "apricot",
            "<>a*"
        );
    }

    @Test
    public void testEqualsTextOperator() {
        this.testTrue(
            "Apple",
            "=apple"
        );
    }

    @Test
    public void testNullWithGreaterThanReturnsFalse() {
        this.testFalse(
            (Object) null,
            "<10"
        );
    }

    @Test
    public void testNullWithNotEqualsReturnsTrue() {
        this.testTrue(
            (Object) null,
            "<>10"
        );
    }

    @Test
    public void testNonNumericTextWithGreaterThanReturnsFalse() {
        this.testFalse(
            "hello",
            ">10"
        );
    }

    @Test
    public void testEmptyCriteriaMatchesNull() {
        this.testTrue(
            (Object) null,
            ""
        );
    }

    @Test
    public void testNotEmptyCriteriaMatchesNonNull() {
        this.testTrue(
            "abc",
            "<>"
        );
    }

    @Test
    public void testNotEmptyCriteriaDoesNotMatchNull() {
        this.testFalse(
            (Object) null,
            "<>"
        );
    }

    private void testTrue(final Object value,
                          final Object condition) {
        this.testTrue(
            SpreadsheetExpressionFunctionNumberIfPredicate.with(
                condition,
                this.context()
            ),
            value
        );
    }

    private void testFalse(final Object value,
                           final Object condition) {
        this.testFalse(
            SpreadsheetExpressionFunctionNumberIfPredicate.with(
                condition,
                this.context()
            ),
            value
        );
    }

    private SpreadsheetExpressionEvaluationContext context() {
        final SpreadsheetMetadata metadata = SpreadsheetMetadata.EMPTY
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_NAME, SPREADSHEET_NAME)
            .set(SpreadsheetMetadataPropertyName.LOCALE, LOCALE)
            .loadFromLocale(
                CURRENCY_CONTEXT.setLocaleContext(
                    LocaleContexts.jre(LOCALE)
                )
            ).set(
                SpreadsheetMetadataPropertyName.AUDIT_INFO,
                AUDIT_INFO
            ).set(SpreadsheetMetadataPropertyName.CELL_CHARACTER_WIDTH, 1)
            .set(SpreadsheetMetadataPropertyName.DATE_OFFSET, Converters.EXCEL_1904_DATE_SYSTEM_OFFSET)
            .set(SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT, DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT)
            .set(SpreadsheetMetadataPropertyName.DEFAULT_YEAR, 20)
            .set(SpreadsheetMetadataPropertyName.EXPRESSION_NUMBER_KIND, ExpressionNumberKind.BIG_DECIMAL)
            .set(SpreadsheetMetadataPropertyName.FORMULA_CONVERTER, ConverterSelector.parse("collection(null-to-number, simple, text, number, value)"))
            .set(SpreadsheetMetadataPropertyName.PRECISION, MathContext.DECIMAL32.getPrecision())
            .set(SpreadsheetMetadataPropertyName.ROUNDING_MODE, RoundingMode.HALF_UP)
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern("#.###").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TEXT_FORMATTER, SpreadsheetPattern.parseTextFormatPattern("@@").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TWO_DIGIT_YEAR, 20)
            .setDefaults(SpreadsheetMetadata.NON_LOCALE_DEFAULTS);

        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setSpreadsheetId(OPTIONAL_SPREADSHEET_ID);

        return SpreadsheetExpressionEvaluationContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            SpreadsheetMetadata.NO_CELL,
            SpreadsheetExpressionReferenceLoaders.fake(),
            SPREADSHEET_LABEL_NAME_RESOLVER,
            SpreadsheetContexts.fixedSpreadsheetId(
                MEDIA_TYPE_DETECTOR,
                SPREADSHEET_METADATA_CREATOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                new FakeSpreadsheetStoreRepository() {
                    @Override
                    public SpreadsheetMetadataStore metadatas() {
                        return new FakeSpreadsheetMetadataStore() {
                            @Override
                            public Optional<SpreadsheetMetadata> load(final SpreadsheetId id) {
                                return Optional.ofNullable(
                                    id.equals(SPREADSHEET_ID) ?
                                        metadata :
                                        null
                                );
                            }
                        };
                    }
                },
                (c) -> {
                    throw new UnsupportedOperationException();
                }, // Function<SpreadsheetEngineContext, Router<HttpRequestAttribute<?>, HttpHandler>> httpRouterFactory
                CURRENCY_LOCALE_CONTEXT,
                spreadsheetEnvironmentContext,
                SPREADSHEET_PROVIDER,
                PROVIDER_CONTEXT
            ),
            TERMINAL_CONTEXT
        );
    }
}
