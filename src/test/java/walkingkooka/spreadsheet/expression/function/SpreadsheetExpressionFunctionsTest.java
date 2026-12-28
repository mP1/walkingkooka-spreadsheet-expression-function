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
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.color.Color;
import walkingkooka.color.RgbColorComponent;
import walkingkooka.color.WebColorName;
import walkingkooka.convert.Converters;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.environment.AuditInfo;
import walkingkooka.environment.EnvironmentContext;
import walkingkooka.environment.EnvironmentContextTesting;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.io.FakeTextReader;
import walkingkooka.io.TextReader;
import walkingkooka.io.TextReaders;
import walkingkooka.locale.LocaleContexts;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.logging.LoggerPath;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.net.HostAddress;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.http.server.HttpHandler;
import walkingkooka.net.http.server.HttpHandlerContext;
import walkingkooka.net.http.server.HttpRequestAttribute;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.plugin.ProviderContexts;
import walkingkooka.reflect.PublicStaticHelperTesting;
import walkingkooka.route.Router;
import walkingkooka.spreadsheet.FakeSpreadsheetContext;
import walkingkooka.spreadsheet.SpreadsheetContexts;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorAliasSet;
import walkingkooka.spreadsheet.convert.provider.SpreadsheetConvertersConverterProviders;
import walkingkooka.spreadsheet.engine.SpreadsheetEngine;
import walkingkooka.spreadsheet.engine.SpreadsheetEngineContext;
import walkingkooka.spreadsheet.engine.SpreadsheetEngineContextTesting;
import walkingkooka.spreadsheet.engine.SpreadsheetEngineContexts;
import walkingkooka.spreadsheet.engine.SpreadsheetEngines;
import walkingkooka.spreadsheet.engine.SpreadsheetMetadataMode;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextFactory;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterAliasSet;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContexts;
import walkingkooka.spreadsheet.expression.function.provider.SpreadsheetExpressionFunctionProviders;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterAliasSet;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterAliasSet;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserAliasSet;
import walkingkooka.spreadsheet.provider.SpreadsheetProvider;
import walkingkooka.spreadsheet.provider.SpreadsheetProviders;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReferenceLoaders;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.storage.SpreadsheetStorageContext;
import walkingkooka.spreadsheet.storage.SpreadsheetStorages;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepository;
import walkingkooka.spreadsheet.validation.form.SpreadsheetForms;
import walkingkooka.spreadsheet.value.HasSpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.spreadsheet.value.SpreadsheetErrorKind;
import walkingkooka.spreadsheet.value.SpreadsheetValueType;
import walkingkooka.storage.Storage;
import walkingkooka.storage.StorageContexts;
import walkingkooka.storage.StorageEnvironmentContext;
import walkingkooka.storage.StorageEnvironmentContextTesting;
import walkingkooka.storage.StorageEnvironmentContexts;
import walkingkooka.storage.StorageMountPoint;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValue;
import walkingkooka.storage.StorageValueInfo;
import walkingkooka.storage.StorageValueInfoList;
import walkingkooka.storage.Storages;
import walkingkooka.terminal.FakeTerminalContext;
import walkingkooka.terminal.TerminalContext;
import walkingkooka.terminal.TerminalContexts;
import walkingkooka.terminal.TerminalId;
import walkingkooka.terminal.logging.TerminalCanLogs;
import walkingkooka.text.CharSequences;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.MultiLineText;
import walkingkooka.text.cursor.TextCursors;
import walkingkooka.text.printer.Printer;
import walkingkooka.text.printer.Printers;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.expression.ExpressionFunctionName;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfo;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProvider;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.pointer.JsonPointer;
import walkingkooka.tree.json.select.JsonSelector;
import walkingkooka.tree.text.Border;
import walkingkooka.tree.text.Length;
import walkingkooka.tree.text.Margin;
import walkingkooka.tree.text.Padding;
import walkingkooka.tree.text.TextAlign;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.validation.ValidationChoice;
import walkingkooka.validation.ValidationChoiceList;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.form.provider.FormHandlerAliasSet;
import walkingkooka.validation.provider.ValidatorAliasSet;
import walkingkooka.validation.provider.ValidatorSelector;

import java.lang.reflect.Method;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SpreadsheetExpressionFunctionsTest implements PublicStaticHelperTesting<SpreadsheetExpressionFunctions>,
    HasSpreadsheetMetadataTesting,
    TreePrintableTesting,
    EnvironmentContextTesting,
    SpreadsheetEngineContextTesting,
    StorageEnvironmentContextTesting {

    private final static ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> EXPRESSION_FUNCTION_PROVIDER = SpreadsheetExpressionFunctionProviders.expressionFunctionProvider(walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY);

    private final static Function<SpreadsheetEngineContext, Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>>> HATEOS_ROUTER_FACTORY = (SpreadsheetEngineContext c) ->
        new Router<>() {
            @Override
            public Optional<HttpHandler<HttpHandlerContext>> route(final Map<HttpRequestAttribute<?>, Object> parameters) {
                throw new UnsupportedOperationException();
            }
        };

    // wizard function names are all case-insensitive...................................................................

    @Test
    public void testCellFindWizardHelperFunctionConstants() {
        this.checkEquals(
            Sets.empty(),
            Arrays.stream(
                    SpreadsheetExpressionFunctions.class.getDeclaredFields()
                ).filter(m -> m.getType() == ExpressionFunctionName.class)
                .filter(m -> {
                        try {
                            return ExpressionFunctionName.class.cast(m.get(null))
                                .caseSensitivity() != walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY;
                        } catch (final Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                ).collect(Collectors.toSet())
        );
    }

    // all functions have case-insensitive names........................................................................

    @Test
    public void testFunctionsHaveCaseInsensitiveNames() {
        this.checkEquals(
            "",
            Arrays.stream(
                    SpreadsheetExpressionFunctions.class.getMethods()
                ).filter(m -> m.getReturnType() == ExpressionFunction.class)
                .filter(m -> {
                        try {
                            final ExpressionFunction<ExpressionFunctionName, ?> function = ExpressionFunction.class.cast(m.invoke(null));
                            final ExpressionFunctionName name = function.name()
                                .orElseThrow(() -> new IllegalStateException("Missing function name " + m.toGenericString()));

                            return name.caseSensitivity() != walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY;
                        } catch (final Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                ).map(Method::getName)
                .sorted()
                .collect(Collectors.joining("\n"))
        );
    }

    // error handling tests.............................................................................................

    @Test
    public void testEvaluateWithIncompleteExpression() {
        this.evaluateAndValueCheck(
            "=1+",
            SpreadsheetErrorKind.ERROR.setMessage(
                "End of text, expected LAMBDA_FUNCTION | NAMED_FUNCTION | \"TRUE\" | \"FALSE\" | LABEL | CELL_RANGE | CELL | GROUP | NEGATIVE | \"#.#E+#;#.#%;#.#;#%;#\" | TEXT | \"#NULL!\" | \"#DIV/0!\" | \"#VALUE!\" | \"#REF!\" | \"#NAME?\" | \"#NAME?\" | \"#NUM!\" | \"#N/A\" | \"#ERROR\" | \"#SPILL!\" | \"#CALC!\""
            )
        );
    }

    @Test
    public void testEvaluateWithEqMissingCell() {
        this.evaluateAndValueCheck(
            "=Z99",
            null
        );
    }

    @Test
    public void testEvaluateWithEqUnknownLabel() {
        this.evaluateAndValueCheck(
            "=Label123",
            SpreadsheetError.selectionNotFound(
                SpreadsheetSelection.labelName("Label123")
            )
        );
    }

    @Test
    public void testEvaluateWithEqUnknownFunction() {
        this.evaluateAndValueCheck(
            "=UnknownFunction123()",
            SpreadsheetError.functionNotFound(
                walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.name("UnknownFunction123")
            )
        );
    }

    @Test
    public void testEvaluateWithExpressionIncludesMissingCell() {
        this.evaluateAndValueCheck(
            "=123+Z99",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    // evaluateAndValueCheck tests......................................................................................

    @Test
    public void testEvaluateWithMathExpression() {
        this.evaluateAndValueCheck(
            "=1+2+3",
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 3)
        );
    }

    @Test
    public void testEvaluateWithExpressionIncludingReferences() {
        this.evaluateAndValueCheck(
            "=1+A2+A3",
            Maps.of(
                "A2", "=2",
                "A3", "=3"
            ),
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 3)
        );
    }

    @Test
    public void testEvaluateWithDivideByZero() {
        this.evaluateAndValueCheck(
            "=1/0",
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
        );
    }

    @Test
    public void testEvaluateWithMathExpressionEvaluation() {
        this.evaluateAndValueCheck(
            "=1+A2+A3",
            Maps.of(
                "A2", "=2"
            ),
            EXPRESSION_NUMBER_KIND.create(
                1 + 2 + 0
            )
        );
    }

    @Test
    public void testEvaluateWithFunctionNameCaseInsensitive() {
        this.evaluateAndValueCheck(
            "=TRUE()",
            true
        );
    }

    // function tests...................................................................................................

    @Test
    public void testEvaluateAbsInvalidParameterTypeFails() {
        this.evaluateAndValueCheck(
            "=abs(\"Hello\")",
            SpreadsheetErrorKind.VALUE.setMessage("abs: number: Cannot convert \"Hello\" to ExpressionNumber")
        );
    }

    @Test
    public void testEvaluateAbs() {
        this.evaluateAndValueCheck(
            "=abs(-1.5)+abs(0.5)",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateAcosWithString() {
        this.evaluateAndValueCheck(
            "=acos(\"0.5\")",
            EXPRESSION_NUMBER_KIND.create(1.047198)
        );
    }

    @Test
    public void testEvaluateAcosWithNumber() {
        this.evaluateAndValueCheck(
            "=acos(0.5)",
            EXPRESSION_NUMBER_KIND.create(1.047198)
        );
    }

    @Test
    public void testEvaluateAddress() {
        this.evaluateAndValueCheck(
            "=address(1, 2)",
            SpreadsheetSelection.parseCell("$B$1")
        );
    }

    @Test
    public void testEvaluateAndTrueTrue() {
        this.evaluateAndValueCheck(
            "=and(true(), true())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateAndTrue1() {
        this.evaluateAndValueCheck(
            "=and(true(), 1)",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateAndTrue0() {
        this.evaluateAndValueCheck(
            "=and(true(), 0)",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateAndTrueTrueTrue() {
        this.evaluateAndValueCheck(
            "=and(true(), true(), true())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateAndStringLiteralTrueStringLiteralTrue() {
        this.evaluateAndValueCheck(
            "=and(\"true\", \"true\")",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateAsinWithNumber() {
        this.evaluateAndValueCheck(
            "=asin(0.5)",
            EXPRESSION_NUMBER_KIND.create(0.5235988)
        );
    }

    @Test
    public void testEvaluateAsinWithString() {
        this.evaluateAndValueCheck(
            "=asin(\"0.5\")",
            EXPRESSION_NUMBER_KIND.create(0.5235988)
        );
    }

    @Test
    public void testEvaluateAtanWithNumber() {
        this.evaluateAndValueCheck(
            "=atan(0.5)",
            EXPRESSION_NUMBER_KIND.create(0.4636476)
        );
    }

    @Test
    public void testEvaluateAtanWithString() {
        this.evaluateAndValueCheck(
            "=atan(\"0.5\")",
            EXPRESSION_NUMBER_KIND.create(0.4636476)
        );
    }

    @Test
    public void testEvaluateAverage() {
        this.evaluateAndValueCheck(
            "=average(1,20,300,B1:D1)",
            Maps.of(
                "B1", "1000",
                "C1", "2000",
                "D1", "3000"
            ),
            EXPRESSION_NUMBER_KIND.create(1053.5)
        );
    }

    @Test
    public void testEvaluateAverageIfSomeValuesFiltered() {
        this.evaluateAndValueCheck(
            "=averageIf(A2:A4, \">100\")",
            Maps.of(
                "A2", "=1", //
                "A3", "=200", //
                "A4", "=\"400\"" // string with number converted
            ),
            EXPRESSION_NUMBER_KIND.create(600 / 2)
        );
    }

    @Test
    public void testEvaluateBadge() {
        this.evaluateAndValueCheck(
            "=badge(\"BadgeText111\", \"ChildTextNode222\")",
            TextNode.badge("BadgeText111")
                .appendChild(
                    TextNode.text("ChildTextNode222")
                )
        );
    }

    @Test
    public void testEvaluateBase() {
        this.evaluateAndValueCheck(
            "=base(13, 2)",
            "1101"
        );
    }

    @Test
    public void testEvaluateBin2Dec() {
        this.evaluateAndValueCheck(
            "=bin2dec(\"1101\")",
            "13"
        );
    }

    @Test
    public void testEvaluateBin2Hex() {
        this.evaluateAndValueCheck(
            "=bin2hex(\"1101\")",
            "d"
        );
    }

    @Test
    public void testEvaluateBin2Oct() {
        this.evaluateAndValueCheck(
            "=bin2oct(\"1001\")",
            "11"
        );
    }

    @Test
    public void testEvaluateBitAndWithNumbers() {
        this.evaluateAndValueCheck(
            "=bitand(14, 7)",
            EXPRESSION_NUMBER_KIND.create(6)
        );
    }

    @Test
    public void testEvaluateBitAndWithString() {
        this.evaluateAndValueCheck(
            "=bitand(\"14\", \"7\")",
            EXPRESSION_NUMBER_KIND.create(6)
        );
    }

    @Test
    public void testEvaluateBitOrWithNumbers() {
        this.evaluateAndValueCheck(
            "=bitor(3, 6)",
            EXPRESSION_NUMBER_KIND.create(7)
        );
    }

    @Test
    public void testEvaluateBitOrWithStrings() {
        this.evaluateAndValueCheck(
            "=bitor(\"3\", \"6\")",
            EXPRESSION_NUMBER_KIND.create(7)
        );
    }

    @Test
    public void testEvaluateBitXorWithNumbers() {
        this.evaluateAndValueCheck(
            "=bitxor(7, 3)",
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateBitXorWithStrings() {
        this.evaluateAndValueCheck(
            "=bitxor(\"7\", \"3\")",
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateBorderWithString() {
        final Border border = Border.parse("BLACK SOLID 1px");

        this.evaluateAndValueCheck(
            "=border(\"@\")"
                .replace("@", border.text()),
            border
        );
    }

    @Test
    public void testEvaluateCeilWithNumber() {
        this.evaluateAndValueCheck(
            "=ceil(1.75)",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateCeilWithString() {
        this.evaluateAndValueCheck(
            "=ceil(\"1.75\")",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateCell() {
        this.evaluateAndValueCheck(
            "=cell(\"address\", B2)",
            Maps.of("b2", "=1*2"),
            SpreadsheetSelection.parseCell("B2")
        );
    }

    @Test
    public void testEvaluateCellCurrency() {
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellCurrency()")
                    .setValueType(
                        Optional.of(SpreadsheetValueType.ANY)
                    )
            ).setCurrency(OPTIONAL_DIFFERENT_CURRENCY),
            DIFFERENT_CURRENCY
        );
    }

    @Test
    public void testEvaluateCellDateTimeSymbols() {
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellDateTimeSymbols()")
            ).setDateTimeSymbols(OPTIONAL_DATE_TIME_SYMBOLS),
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testEvaluateCellDecimalNumberSymbols() {
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellDecimalNumberSymbols()")
            ).setDecimalNumberSymbols(OPTIONAL_DECIMAL_NUMBER_SYMBOLS),
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testEvaluateCellFormatter() {
        final SpreadsheetFormatterSelector formatter = SpreadsheetFormatterSelector.parse("text @");
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellFormatter()")
            ).setFormatter(
                Optional.of(formatter)
            ),
            formatter
        );
    }

    @Test
    public void testEvaluateCellLocale() {
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellLocale()")
            ).setLocale(
                OPTIONAL_DIFFERENT_LOCALE
            ),
            DIFFERENT_LOCALE
        );
    }

    @Test
    public void testEvaluateCellValidator() {
        // any other validator will fail to validate the formula
        final ValidatorSelector validator = ValidatorSelector.parse("non-null");
        this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=cellValidator()")
            ).setValidator(
                Optional.of(validator)
            ),
            validator
        );
    }

    @Test
    public void testEvaluateCellValueMissing() {
        // cellValue cannot be used within a regular formula because it tries to get the value from itself.
        // it is intended to be only used within find/highlighting queries.
        this.evaluateAndValueCheck(
            "=cellValue()",
            Maps.of("A1", "=1*2*3*4"),
            null
        );
    }

    @Test
    public void testEvaluateCellValueType() {
        this.evaluateAndValueCheck(
            "=cellValueType()",
            Maps.of("A1", "=1*2*3*4"),
            null
        );
    }

    @Test
    public void testEvaluateCharWithNumber65() {
        this.evaluateAndValueCheck(
            "=char(65)",
            'A'
        );
    }

    @Test
    public void testEvaluateCharWithString65() {
        this.evaluateAndValueCheck(
            "=char(\"65\")",
            'A'
        );
    }

    @Test
    public void testEvaluateChooseFirst() {
        this.evaluateAndValueCheck(
            "=choose(1, 111, 222, 333)",
            EXPRESSION_NUMBER_KIND.create(111)
        );
    }

    @Test
    public void testEvaluateChooseSecond() {
        this.evaluateAndValueCheck(
            "=choose(2, 111, 222, 333)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateChooseThird() {
        this.evaluateAndValueCheck(
            "=choose(3, 111, true(), \"Third\")",
            "Third"
        );
    }

    @Test
    public void testEvaluateClean() {
        this.evaluateAndValueCheck(
            "=clean(\"\t\nNeeds cleaning \r\")",
            "Needs cleaning "
        );
    }

    @Test
    public void testEvaluateCodeCapitalA() {
        this.evaluateAndValueCheck(
            "=code(\"A\")",
            EXPRESSION_NUMBER_KIND.create(65)
        );
    }

    @Test
    public void testEvaluateColorWithString() {
        this.evaluateAndValueCheck(
            "=color(\"#123456\")",
            Color.parse("#123456")
        );
    }

    @Test
    public void testEvaluateColorWithStringStringString() {
        this.evaluateAndValueCheck(
            "=color(\"1\",\"2\",\"3\")",
            Color.parse("#010203")
        );
    }

    @Test
    public void testEvaluateColorWithNumberNumberNumber() {
        this.evaluateAndValueCheck(
            "=color(1,2,3)",
            Color.parse("#010203")
        );
    }

    @Test
    public void testEvaluateColumnWithCell() {
        this.evaluateAndValueCheck(
            "=column(C1)",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateColumnWithString() {
        this.evaluateAndValueCheck(
            "=column(\"C1\")",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateColumns() {
        this.evaluateAndValueCheck(
            "=columns(Z99)",
            EXPRESSION_NUMBER_KIND.create(1)
        );
    }

    @Test
    public void testEvaluateColumnsWithString() {
        this.evaluateAndValueCheck(
            "=columns(\"Z99\")",
            EXPRESSION_NUMBER_KIND.create(1)
        );
    }

    @Test
    public void testEvaluateColumnsWithRange() {
        this.evaluateAndValueCheck(
            "=columns(B1:D1)",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateConcatNumber() {
        this.evaluateAndValueCheck(
            "=concat(1.25)",
            this.metadataWithStrangeNumberFormatPattern(),
            "1.25"
        );
    }

    @Test
    public void testEvaluateConcatString() {
        this.evaluateAndValueCheck(
            "=concat(\"abc\")",
            this.metadataWithStrangeNumberFormatPattern(),
            "abc"
        );
    }

    @Test
    public void testEvaluateConcatSingleValues() {
        this.evaluateAndValueCheck(
            "=concat(A2,A3)",
            Maps.of("A2", "'abc", "A3", "'123"),
            this.metadataWithStrangeNumberFormatPattern(),
            "abc123"
        );
    }

    @Test
    public void testEvaluateConcatRange() {
        this.evaluateAndValueCheck(
            "=concat(A2:A3)",
            Maps.of("A2", "'abc", "A3", "'123"),
            this.metadataWithStrangeNumberFormatPattern(),
            "abc123"
        );
    }

    @Test
    public void testEvaluateConcatRangeIncludesNumbers() {
        this.evaluateAndValueCheck(
            "=concat(A2:A3)",
            Maps.of("A2", "'abc", "A3", "=123"),
            this.metadataWithStrangeNumberFormatPattern(),
            "abc123"
        );
    }

    @Test
    public void testEvaluateConcatRangeMissingCell() {
        this.evaluateAndValueCheck(
            "=concat(A2:A5)",
            Maps.of("A2", "'abc", "A4", "'123"),
            this.metadataWithStrangeNumberFormatPattern(),
            "abc123"
        );
    }

    @Test
    public void testEvaluateConcatSingleValuesAndRange() {
        this.evaluateAndValueCheck(
            "=concat(\"First\",A2:A3,\"!!!\",B1:B2)",
            Maps.of(
                "A2", "'abc",
                "A3", "'123",
                "B1", "'SecondLast",
                "B2", "'Last"
            ),
            this.metadataWithStrangeNumberFormatPattern(),
            "Firstabc123!!!SecondLastLast"
        );
    }

    @Test
    public void testEvaluateCosWithString() {
        this.evaluateAndValueCheck(
            "=cos(\"1\")",
            EXPRESSION_NUMBER_KIND.create(0.5403023)
        );
    }

    @Test
    public void testEvaluateCosWithNumber() {
        this.evaluateAndValueCheck(
            "=cos(1)",
            EXPRESSION_NUMBER_KIND.create(0.5403023)
        );
    }

    @Test
    public void testEvaluateCoshWithNumber() {
        this.evaluateAndValueCheck(
            "=cosh(1)",
            EXPRESSION_NUMBER_KIND.create(1.543081)
        );
    }

    @Test
    public void testEvaluateCountWithDate() {
        this.evaluateAndValueCheck(
            "=count(date(1999, 12, 31))",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountWithDateTime() {
        this.evaluateAndValueCheck(
            "=count(now())",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountWithNumber() {
        this.evaluateAndValueCheck(
            "=count(1)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountWithString() {
        this.evaluateAndValueCheck(
            "=count(\"abc\")",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountWithStringConvertible() {
        this.evaluateAndValueCheck(
            "=count(\"123\")",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountWithTime() {
        this.evaluateAndValueCheck(
            "=count(time(12, 58, 59))",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountWithRangeOfNumbers() {
        this.evaluateAndValueCheck(
            "=count(A2:A4)",
            Maps.of(
                "A2", "=1",
                "A3", "=20",
                "A4", "=300"
            ),
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateCountWithRangeIncludesEmptyCells() {
        this.evaluateAndValueCheck(
            "=count(A2:A4)",
            Maps.of(
                "A2", "=1",
                "A4", "=300"
            ),
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateCountWithRangeIncludesStrings() {
        this.evaluateAndValueCheck(
            "=count(A2:A4)",
            Maps.of(
                "A2", "=1",
                "A3", "=\"2\"", // string not converted
                "A4", "=\"abc\""
            ),
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountWithRangeMixed() {
        this.evaluateAndValueCheck(
            "=count(A2:A7)",
            Maps.of(
                "A2", "=1", // 1
                "A3", "=today()", // 2 LocalDate
                "A4", "=now()", // 3 LocalDateTime
                "A5", "=\"2\"", // string with number - doesnt count
                "A6", "=\"abc\""
            ),
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateCountAEmptyString() {
        this.evaluateAndValueCheck(
            "=countA(\"\")",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountAMissingCell() {
        this.evaluateAndValueCheck(
            "=countA(Z99)", // becomes a #NAME which is ignored
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountARangeOfMixedValues() {
        this.evaluateAndValueCheck(
            "=countA(A2:A8)",
            Maps.of(
                "A2", "=1", // 1
                "A3", "=today()", // 2 LocalDate
                "A4", "=now()", // 3 LocalDateTime
                "A5", "=\"2\"", // 4 string with number
                "A6", "=\"abc\"", // 5
                "A7", "\"\"" // 6
            ),
            EXPRESSION_NUMBER_KIND.create(6)
        );
    }

    @Test
    public void testEvaluateCountBlankEmptyString() {
        this.evaluateAndValueCheck(
            "=countBlank(\"\")",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountBlankNotEmptyString() {
        this.evaluateAndValueCheck(
            "=countBlank(\"not-empty\")",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountBlankMissingCell() {
        this.evaluateAndValueCheck(
            "=countBlank(Z99)", // becomes a #REF which counts as a non empty cell
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountBlankRangeOfMixedValues() {
        this.evaluateAndValueCheck(
            "=countBlank(A2:A8)",
            Maps.of(
                "A2", "=1", //
                "A3", "=today()", // LocalDate
                "A4", "=now()", // LocalDateTime
                "A5", "=\"2\"", // string with number
                "A6", "=\"abc\"", //
                "A8", "=\"\"" // not blank
            ),
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountIfOne() {
        this.evaluateAndValueCheck(
            "=countIf(123, 123)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCountIfZero() {
        this.evaluateAndValueCheck(
            "=countIf(123, 456)",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateCountIfSomeValuesFiltered() {
        this.evaluateAndValueCheck(
            "=countIf(A2:A5, \">99+1\")",
            Maps.of(
                "A2", "=1", //
                "A3", "=2", //
                "A4", "=now()", // will be > 100
                "A5", "=\"200\"" // string are ignored
            ),
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateCreateSpreadsheetMetadataWithoutLocale() {
        this.evaluateAndValueCheck(
            "=createSpreadsheetMetadata()",
            SPREADSHEET_METADATA.set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                SpreadsheetId.with(
                    SPREADSHEET_ID.value() + 4
                )
            )
        );
    }

    @Test
    public void testEvaluateCreateSpreadsheetMetadataWithLocale() {
        this.evaluateAndValueCheck(
            "=createSpreadsheetMetadata(\"en-NZ\")",
            SPREADSHEET_METADATA.set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                SpreadsheetId.with(
                    SPREADSHEET_ID.value() + 4
                )
            ).set(
                SpreadsheetMetadataPropertyName.LOCALE,
                DIFFERENT_LOCALE
            )
        );
    }

    @Test
    public void testEvaluateCurrency() {
        this.evaluateAndValueCheck(
            "=currency(\"AUD\")",
            CURRENCY
        );
    }

    @Test
    public void testEvaluateCurrencyCode() {
        this.evaluateAndValueCheck(
            "=currencyCode(\"AUD\")",
            CURRENCY_CODE
        );
    }

    @Test
    public void testEvaluateCurrencyCode2() {
        this.evaluateAndValueCheck(
            "=currencyCode(\"NZD\")",
            DIFFERENT_CURRENCY_CODE
        );
    }

    @Test
    public void testEvaluateCurrencyValue() {
        this.evaluateAndValueCheck(
            "=currencyValue(\"NZD 1.5\")",
            CurrencyValue.with(
                EXPRESSION_NUMBER_KIND.create(1.5),
                DIFFERENT_CURRENCY_CODE
            )
        );
    }

    @Test
    public void testEvaluateDate() {
        this.evaluateAndValueCheck(
            "=date(1999, 12, 31)",
            LocalDate.of(1999, 12, 31)
        );
    }

    @Test
    public void testEvaluateDay() {
        this.evaluateAndValueCheck(
            "=day(date(1999, 12, 31))",
            EXPRESSION_NUMBER_KIND.create(31)
        );
    }

    @Test
    public void testEvaluateDays() {
        this.evaluateAndValueCheck(
            "=days(date(2000, 1, 28), date(1999, 12, 31))",
            EXPRESSION_NUMBER_KIND.create(28)
        );
    }

    @Test
    public void testEvaluateDebug() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.DEBUG);

        this.evaluateAndPrintedCheck(
            "=debug(\"debug-message-111\")",
            spreadsheetEnvironmentContext,
            (Object) null, // expected value
            "DEBUG environmentValue currentWorkingDirectory change null to /current1/working2/directory3\n" +
                "DEBUG environmentValue homeDirectory change null to /users/user123@example.com\n" +
                "DEBUG environmentValue serverUrl change null to https://example.com\n" +
                "DEBUG environmentValue terminalId change null to 1\n" +
                "DEBUG environmentValue spreadsheetId change null to 123\n" +
                "DEBUG debug-message-111\n" // output
        );
    }

    @Test
    public void testEvaluateDec2BinFromString() {
        this.evaluateAndValueCheck(
            "=dec2bin(\"14\")",
            "1110"
        );
    }

    @Test
    public void testEvaluateDec2BinWithNumber() {
        this.evaluateAndValueCheck(
            "=dec2bin(14)",
            "1110"
        );
    }

    @Test
    public void testEvaluateDec2BinWithString() {
        this.evaluateAndValueCheck(
            "=dec2bin(\"14\")",
            "1110"
        );
    }

    @Test
    public void testEvaluateDec2HexWithNumber() {
        this.evaluateAndValueCheck(
            "=dec2hex(255)",
            "ff"
        );
    }

    @Test
    public void testEvaluateDec2HexWithString() {
        this.evaluateAndValueCheck(
            "=dec2hex(\"255\")",
            "ff"
        );
    }

    @Test
    public void testEvaluateDec2OctWithString() {
        this.evaluateAndValueCheck(
            "=dec2oct(255)",
            "377"
        );
    }

    @Test
    public void testEvaluateDec2OctWithNumber() {
        this.evaluateAndValueCheck(
            "=dec2oct(255)",
            "377"
        );
    }

    @Test
    public void testEvaluateDegreesWithNumber() {
        this.evaluateAndValueCheck(
            "=degrees(1.5)",
            EXPRESSION_NUMBER_KIND.create(85.943655)
        );
    }

    @Test
    public void testEvaluateDegreesWithString() {
        this.evaluateAndValueCheck(
            "=degrees(\"1.5\")",
            EXPRESSION_NUMBER_KIND.create(85.943655)
        );
    }

    @Test
    public void testEvaluateDecimal() {
        this.evaluateAndValueCheck(
            "=decimal(\"11\", 2)",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateDeleteSpreadsheetId() {
        this.checkEquals(
            Long.valueOf(0x124),
            SPREADSHEET_ID.value() + 1
        );

        final SpreadsheetEngineContext context = this.evaluateAndPrintedCheck(
            "=deleteSpreadsheetMetadata(\"/124\")",
            (Object) null, // expected value
            ""// printed
        );

        this.checkEquals(
            null,
            context.loadMetadata(
                SpreadsheetId.with(0x124)
            ).orElse(null)
        );
    }

    @Test
    public void testEvaluateDeleteStorage() {
        this.evaluateAndPrintedCheck(
            "=deleteStorage(\"/parent123/file.json\")",
            (Object) null, // expected value
            ""// printed
        );
    }

    @Test
    public void testEvaluateDeltaNumbersEquals() {
        this.evaluateAndValueCheck(
            "=delta(1.25, \"1.25\")",
            true
        );
    }

    @Test
    public void testEvaluateDollarWithNumberAndMissingDecimals() {
        this.evaluateAndValueCheck(
            "=dollar(123.4567)",
            "$123.46"
        );
    }

    @Test
    public void testEvaluateDollarWithStringAndMissingDecimals() {
        this.evaluateAndValueCheck(
            "=dollar(\"123.4567\")",
            "$123.46"
        );
    }

    @Test
    public void testEvaluateDollarWithNumberAndPlus2Decimals() {
        this.evaluateAndValueCheck(
            "=dollar(123.4567, 2)",
            "$123.46"
        );
    }

    @Test
    public void testEvaluateDollarWithNumberAndMinus2Decimals() {
        this.evaluateAndValueCheck(
            "=dollar(123.4567, -2)",
            "$100"
        );
    }

    @Test
    public void testEvaluateE() {
        this.evaluateAndValueCheck(
            "=e()",
            EXPRESSION_NUMBER_KIND.create(2.718282)
        );
    }

    @Test
    public void testEvaluateEmailAddress() {
        this.evaluateAndValueCheck(
            "=emailAddress(\"user@example.com\")",
            EmailAddress.parse("user@example.com")
        );
    }

    @Test
    public void testEvaluateEval() {
        this.evaluateAndValueCheck(
            "=eval(\"11+22\")",
            EXPRESSION_NUMBER_KIND.create(
                11 + 22
            )
        );
    }

    @Test
    public void testEvaluateEven() {
        this.evaluateAndValueCheck(
            "=even(1.7)",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateExactDifferentCaseStrings() {
        this.evaluateAndValueCheck(
            "=exact(\"ABC\", \"abc\")",
            false
        );
    }

    @Test
    public void testEvaluateExactSameStrings() {
        this.evaluateAndValueCheck(
            "=exact(\"ABC\", \"ABC\")",
            true
        );
    }

    @Test
    public void testEvaluateExactSameString2() {
        this.evaluateAndValueCheck(
            "=exact(\"12.5\",12.5)",
            true
        );
    }

    @Test
    public void testEvaluateExpWithNumber() {
        this.evaluateAndValueCheck(
            "=exp(1)",
            EXPRESSION_NUMBER_KIND.create(2.718282)
        );
    }

    @Test
    public void testEvaluateExpWithString() {
        this.evaluateAndValueCheck(
            "=exp(\"1\")",
            EXPRESSION_NUMBER_KIND.create(2.718282)
        );
    }

    @Test
    public void testEvaluateFalse() {
        this.evaluateAndValueCheck(
            "=false()",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateFileStorage() {
        this.evaluateAndValueCheck(
            "=fileStorage(\".\")",
            Storages.nativeStorage(
                Path.of("."),
                StorageContexts.fake()
            )
        );
    }

    @Test
    public void testEvaluateFindFound() {
        this.evaluateAndValueCheck(
            "=find(\"abc\", \"before abc\")",
            EXPRESSION_NUMBER_KIND.create(1 + "before ".length())
        );
    }

    @Test
    public void testEvaluateFindNotFound() {
        this.evaluateAndValueCheck(
            "=find(\"Not found\", \"123\")",
            SpreadsheetErrorKind.VALUE.setMessage("\"Not found\" not found in \"123\"")
        );
    }

    @Test
    public void testEvaluateFixedWithNumber() {
        this.evaluateAndValueCheck(
            "=fixed(123.456)",
            "123.46"
        );
    }

    @Test
    public void testEvaluateFixedWithNumberAndDecimals() {
        this.evaluateAndValueCheck(
            "=fixed(123.567, 1)",
            "123.6"
        );
    }

    @Test
    public void testEvaluateFixedWithNumberAndDecimalsAndCommas() {
        this.evaluateAndValueCheck(
            "=fixed(1234.567, 1, false())",
            "1,234.6"
        );
    }

    @Test
    public void testEvaluateFixedWithString() {
        this.evaluateAndValueCheck(
            "=fixed(\"123.456\")",
            "123.46"
        );
    }

    @Test
    public void testEvaluateFlag() {
        this.evaluateAndValueCheck(
            "=flag(\"AU\")",
            TextNode.flag("au")
        );
    }

    @Test
    public void testEvaluateFloorWithNumber() {
        this.evaluateAndValueCheck(
            "=floor(1.8)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateFloorWithString() {
        this.evaluateAndValueCheck(
            "=floor(\"1.8\")",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateFormatValue() {
        this.evaluateAndValueCheck(
            "=formatValue(\"text @@\", \"Hello\")",
            TextNode.text("HelloHello")
        );
    }

    @Test
    public void testEvaluateFormulaText() {
        this.evaluateAndValueCheck(
            "=formulatext(A2)",
            Maps.of("A2", "=1+2+3"),
            "=1+2+3"
        );
    }

    @Test
    public void testEvaluateGetAlpha() {
        this.evaluateAndValueCheck(
            "=getAlpha(color(\"#11223380\"))",
            Color.parseRgb("#11223380")
                .alpha()
        );
    }

    @Test
    public void testEvaluateGetBlue() {
        this.evaluateAndValueCheck(
            "=getBlue(color(\"#11223380\"))",
            Color.parseRgb("#11223380")
                .blue()
        );
    }

    @Test
    public void testEvaluateGetCharset() {
        this.evaluateAndValueCheck(
            "=getCharset()",
            CHARSET
        );
    }

    @Test
    public void testEvaluateGetCurrency() {
        this.evaluateAndValueCheck(
            "=getCurrency()",
            CURRENCY
        );
    }

    @Test
    public void testEvaluateGetCurrentWorkingDirectory() {
        this.evaluateAndValueCheck(
            "=getCurrentWorkingDirectory()",
            CURRENT_WORKING_DIRECTORY
        );
    }

    @Test
    public void testEvaluateGetDateTimeSymbolsWithSpreadsheetCell() {
        this.evaluateAndPrintedCheck(
            "=getDateTimeSymbols(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setDateTimeSymbols(
                Optional.of(DIFFERENT_DATE_TIME_SYMBOLS)
            ),
            DIFFERENT_DATE_TIME_SYMBOLS,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetDateTimeSymbolsWithSpreadsheetCellMissingDateTimeSymbols() {
//        final StorageEnvironmentContext storageEnvironmentContext = ;
//        storageEnvironmentContext.setEnvironmentValue(
//            EnvironmentValueName.with(
//                "SpreadsheetCell",
//                SpreadsheetCell.class
//            ),
//
//        );

        this.evaluateAndPrintedCheck(
            "=getDateTimeSymbols(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ),
            null,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetDecimalNumberSymbolsWithSpreadsheetCell() {
        this.evaluateAndPrintedCheck(
            "=getDecimalNumberSymbols(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setDecimalNumberSymbols(
                Optional.of(DIFFERENT_DECIMAL_NUMBER_SYMBOLS)
            ),
            DIFFERENT_DECIMAL_NUMBER_SYMBOLS,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetEnvAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final String value = "Goodbye!";

        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "Hello",
                String.class
            ),
            value
        );

        this.evaluateAndPrintedCheck(
            "=print(getEnv(\"Hello\"))",
            storageEnvironmentContext,
            value // printed
        );
    }

    @Test
    public void testEvaluateGetEnvAndPrintDifferentLineEnding() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setLineEnding(DIFFERENT_LINE_ENDING);

        final String value = "Goodbye!";

        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "Hello",
                String.class
            ),
            value
        );

        this.evaluateAndPrintedCheck(
            "=print(getEnv(\"Hello\"))",
            storageEnvironmentContext,
            value // printed
        );
    }

    @Test
    public void testEvaluateGetGreen() {
        this.evaluateAndValueCheck(
            "=getGreen(color(\"#11223380\"))",
            Color.parseRgb("#11223380")
                .green()
        );
    }

    @Test
    public void testEvaluateGetFormatterWithSpreadsheetCell() {
        final SpreadsheetFormatterSelector formatter = SpreadsheetFormatterSelector.parse("hello-formatter");

        this.evaluateAndPrintedCheck(
            "=getFormatter(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setFormatter(
                Optional.of(formatter)
            ),
            formatter,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetFormatValue() {
        this.evaluateAndValueCheck(
            "=getFormatValue()",
            SpreadsheetError.referenceNotFound(SpreadsheetExpressionEvaluationContext.FORMAT_VALUE)
        );
    }

    @Test
    public void testEvaluateGetFormulaTextWithSpreadsheetCell() {
        final String formulaText = "=1+2";

        this.evaluateAndPrintedCheck(
            "=getFormulaText(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formulaText)
            ),
            formulaText,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetHomeDirectory() {
        this.evaluateAndValueCheck(
            "=getHomeDirectory()",
            HOME_DIRECTORY
        );
    }
    
    @Test
    public void testEvaluateGetHostWithString() {
        this.evaluateAndValueCheck(
            "=getHost(\"https://example.com/path1\")",
            HostAddress.with("example.com")
        );
    }

    @Test
    public void testEvaluateGetIndentationWithoutParameter() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "SpreadsheetCell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            )
        );

        this.evaluateAndPrintedCheck(
            "=getIndentation(\"    \")",
            storageEnvironmentContext,
            Indentation.SPACES4,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetIndentationWithString() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "SpreadsheetCell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            )
        );

        this.evaluateAndPrintedCheck(
            "=getIndentation()",
            storageEnvironmentContext,
            INDENTATION,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetLineEndingWithoutParameter() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "SpreadsheetCell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            )
        );

        this.evaluateAndPrintedCheck(
            "=getLineEnding(\"crnl\")",
            storageEnvironmentContext,
            LineEnding.CRNL,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetLineEndingWithString() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "SpreadsheetCell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            )
        );

        this.evaluateAndPrintedCheck(
            "=getLineEnding()",
            storageEnvironmentContext,
            LINE_ENDING,
            "" // printed
        );
    }
    
    @Test
    public void testEvaluateGetLocaleWithStringWithLanguageTag() {
        this.evaluateAndValueCheck(
            "=getLocale(\"en-AU\")",
            LOCALE
        );
    }

    @Test
    public void testEvaluateGetLocaleWithSpreadsheetCell() {
        this.evaluateAndPrintedCheck(
            "=getLocale(getEnv(\"SpreadsheetCell\"))",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setLocale(
                Optional.of(DIFFERENT_LOCALE)
            ),
            DIFFERENT_LOCALE,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetRed() {
        this.evaluateAndValueCheck(
            "=getRed(color(\"#11223380\"))",
            Color.parseRgb("#11223380")
                .red()
        );
    }

    @Test
    public void testEvaluateGetSpreadsheetMetadataValueWithPropertyName() {
        this.evaluateAndValueCheck(
            "=getSpreadsheetMetadataValue(\"spreadsheetName\", \"missing!!!\")",
            SPREADSHEET_NAME
        );
    }

    @Test
    public void testEvaluateGetSpreadsheetMetadataValueWithSpreadsheetIdAndPropertyName() {
        this.checkEquals(
            Long.valueOf(0x124),
            SPREADSHEET_ID.value() + 1
        );

        this.evaluateAndValueCheck(
            "=getSpreadsheetMetadataValue(\"124\", \"spreadsheetName\", \"missing!!!\")",
            DIFFERENT_SPREADSHEET_NAME
        );
    }

    @Test
    public void testEvaluateGetStyleWithString() {
        this.evaluateAndValueCheck(
            "=getStyle(\"color: #123456\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            )
        );
    }

    @Test
    public void testEvaluateGetStyleWithHyperlink() {
        this.evaluateAndValueCheck(
            "=getStyle(hyperlink(\"https://example.com\"))",
            TextStyle.EMPTY
        );
    }

    @Test
    public void testEvaluateGetStyleWithSetStyleWithHyperlink() {
        this.evaluateAndValueCheck(
            "=getStyle(setStyle(hyperlink(\"https://example.com\"),\"color: #123456\"))",
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            )
        );
    }

    @Test
    public void testEvaluateGetStyleWithStyledText() {
        this.evaluateAndValueCheck(
            "=getStyle(styledText(\"Hello\",\"color: #123456\"))",
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            )
        );
    }

    @Test
    public void testEvaluateGetTextNodeWithHyperlink() {
        this.evaluateAndValueCheck(
            "=getTextNode(hyperlink(\"https://example.com/123\"))",
            TextNode.hyperlink(Url.parseAbsolute("https://example.com/123"))
        );
    }

    @Test
    public void testEvaluateGetTextNodeWithString() {
        this.evaluateAndValueCheck(
            "=getTextNode(\"Hello123\")",
            TextNode.text("Hello123")
        );
    }

    @Test
    public void testEvaluateGetTimeOffsetWithoutParameter() {
        this.evaluateAndValueCheck(
            "=getTimeOffset()",
            EnvironmentContext.DEFAULT_TIME_OFFSET
        );
    }

    @Test
    public void testEvaluateGetTimeOffsetWithStringWithZoneOffset() {
        this.evaluateAndValueCheck(
            "=getTimeOffset(\"+2\")",
            ZoneOffset.of("+2")
        );
    }
    
    @Test
    public void testEvaluateGetUser() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(DIFFERENT_USER)
        );

        this.evaluateAndPrintedCheck(
            "=getUser()",
            storageEnvironmentContext,
            DIFFERENT_USER,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetValidator() {
        final ValidatorSelector validator = ValidatorSelector.parse("hello-validator-123");

        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "cell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=1")
            ).setValidator(
                Optional.of(validator)
            )
        );

        this.evaluateAndPrintedCheck(
            "=getValidator(getEnv(\"cell\"))",
            storageEnvironmentContext,
            validator,
            "" // printed
        );
    }

    @Test
    public void testEvaluateGetValue() {
        this.evaluateGetValueAndCheck("Hello World 123");
    }

    @Test
    public void testEvaluateGetValue2() {
        this.evaluateGetValueAndCheck(this);
    }

    @Test
    public void testEvaluateGetValueWhenAbsent() {
        this.evaluateGetValueAndCheck(null);
    }

    private void evaluateGetValueAndCheck(final Object value) {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setEnvironmentValue(
            EnvironmentValueName.with(
                "cell",
                SpreadsheetCell.class
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=1")
                    .setValue(
                        Optional.ofNullable(value)
                    )
            )
        );

        this.evaluateAndPrintedCheck(
            "=getValue(getEnv(\"cell\"))",
            storageEnvironmentContext,
            value,
            "" // printed
        );
    }

    @Test
    public void testEvaluateHex2Bin() {
        this.evaluateAndValueCheck(
            "=hex2bin(\"f\")",
            "1111"
        );
    }

    @Test
    public void testEvaluateHex2Dec() {
        this.evaluateAndValueCheck(
            "=hex2dec(\"ff\")",
            "255"
        );
    }

    @Test
    public void testEvaluateHex2Oct() {
        this.evaluateAndValueCheck(
            "=hex2oct(\"ff\")",
            "377"
        );
    }

    @Test
    public void testEvaluateHour() {
        this.evaluateAndValueCheck(
            "=hour(time(12, 58, 59))",
            EXPRESSION_NUMBER_KIND.create(12)
        );
    }

    @Test
    public void testEvaluateIfTrue() {
        this.evaluateAndValueCheck(
            "=if(true(), 111, 222)",
            EXPRESSION_NUMBER_KIND.create(111)
        );
    }

    @Test
    public void testEvaluateIfTrueCaseInsensitiveStringCompare() {
        this.evaluateAndValueCheck(
            "=if(\"abc\" = \"ABC\", 111, 222)",
            EXPRESSION_NUMBER_KIND.create(111)
        );
    }

    @Test
    public void testEvaluateIfTrueCaseInsensitiveStringCompareDifferent() {
        this.evaluateAndValueCheck(
            "=if(\"abc\" = \"different\", 111, 222)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateIfFalse() {
        this.evaluateAndValueCheck(
            "=if(false(), 111, 222)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateIfFalseWithStringLiteralFalse() {
        this.evaluateAndValueCheck(
            "=if(\"false\", 111, 222)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateIfsFirst() {
        this.evaluateAndValueCheck(
            "=ifs(true(), 111, false(), 222)",
            EXPRESSION_NUMBER_KIND.create(111)
        );
    }

//    @Test
//    public void testEvaluateIfsFirstStringLiteralTrue() {
//        this.evaluateAndValueCheck(
//                "=ifs(\"true\", 111, false(), 222)",
//                EXPRESSION_NUMBER_KIND.create(111)
//        );
//    }

    @Test
    public void testEvaluateIfsSecond() {
        this.evaluateAndValueCheck(
            "=ifs(\"abc\"=\"different\", 111, true(), 222)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateIfsSecondStringCaseInsensitiveEquals() {
        this.evaluateAndValueCheck(
            "=ifs(\"abc\"=\"different\", 111, \"same\"=\"SAME\", 222)",
            EXPRESSION_NUMBER_KIND.create(222)
        );
    }

    @Test
    public void testEvaluateIndirect() {
        this.evaluateAndValueCheck(
            "=indirect(\"Z99\")",
            SpreadsheetSelection.parseCell("Z99")
        );
    }

    @Test
    public void testEvaluateIntWithNumber() {
        this.evaluateAndValueCheck(
            "=int(1.8)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateIntWithString() {
        this.evaluateAndValueCheck(
            "=int(\"1.8\")",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateInvertColorWithColor() {
        this.evaluateAndValueCheck(
            "=invertColor(color(\"#123456\"))",
            Color.parse("#123456")
                .invert()
        );
    }

    @Test
    public void testEvaluateInvertColorWithString() {
        this.evaluateAndValueCheck(
            "=invertColor(\"#123456\")",
            Color.parse("#123456")
                .invert()
        );
    }

    @Test
    public void testEvaluateIsBlankNoCell() {
        this.evaluateAndValueCheck(
            "=isBlank(B2)",
            true
        );
    }

    @Test
    public void testEvaluateIsBlankCell() {
        this.evaluateAndValueCheck(
            "=isBlank(B2)",
            Maps.of("B2", "'NotBlank"),
            false
        );
    }

    // isDate only returns true when given a LocalDate or LocalDateTime

    @Test
    public void testEvaluateIsDateWithDate() {
        this.evaluateAndValueCheck(
            "=isDate(today())",
            true
        );
    }

    @Test
    public void testEvaluateIsDateWithNumber() {
        this.evaluateAndValueCheck(
            "=isDate(1)",
            false
        );
    }

    @Test
    public void testEvaluateIsDateWithString() {
        this.evaluateAndValueCheck(
            "=isDate(\"31/12/2000\")",
            false
        );
    }

    @Test
    public void testEvaluateIsDateWithTime() {
        this.evaluateAndValueCheck(
            "=isDate(time(1,1,1))",
            false
        );
    }

    @Test
    public void testEvaluateIsErrWithError() {
        this.evaluateAndValueCheck(
            "=isErr(1/0)",
            true
        );
    }

    @Test
    public void testEvaluateIsErrWithErrorRef() {
        this.evaluateAndValueCheck(
            "=isErr(#REF!)",
            true
        );
    }

    @Test
    public void testEvaluateIsErrWithNumber() {
        this.evaluateAndValueCheck(
            "=isErr(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsErrorWithErroror() {
        this.evaluateAndValueCheck(
            "=isError(1/0)",
            true
        );
    }

    @Test
    public void testEvaluateIsErrorWithNumber() {
        this.evaluateAndValueCheck(
            "=isError(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsEvenWithEvenNumber() {
        this.evaluateAndValueCheck(
            "=isEven(2)",
            true
        );
    }

    @Test
    public void testEvaluateIsEvenWithOddNumber() {
        this.evaluateAndValueCheck(
            "=isEven(1)",
            false
        );
    }

    @Test
    public void testEvaluateIsEvenWithOddNumberStringLiteral() {
        this.evaluateAndValueCheck(
            "=isEven(\"1\")",
            false
        );
    }

    @Test
    public void testEvaluateIsFormulaWithCellWithFormula() {
        this.evaluateAndValueCheck(
            "=isFormula(B2)",
            Maps.of("B2", "=1"),
            true
        );
    }

    @Test
    public void testEvaluateIsFormulaWithMissingCell() {
        this.evaluateAndValueCheck(
            "=isFormula(B2)",
            false
        );
    }

    @Test
    public void testEvaluateIsLogicalWithBooleanTrue() {
        this.evaluateAndValueCheck(
            "=isLogical(true())",
            true
        );
    }

    @Test
    public void testEvaluateIsLogicalWithBooleanFalse() {
        this.evaluateAndValueCheck(
            "=isLogical(false())",
            true
        );
    }

    @Test
    public void testEvaluateIsLogicalWithMissingCell() {
        this.evaluateAndValueCheck(
            "=isLogical(B2)",
            false
        );
    }

    @Test
    public void testEvaluateIsLogicalWithNumber() {
        this.evaluateAndValueCheck(
            "=isLogical(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsLogicalWithString() {
        this.evaluateAndValueCheck(
            "=isLogical(\"abc\")",
            false
        );
    }

    @Test
    public void testEvaluateIsNaWithError() {
        this.evaluateAndValueCheck(
            "=isNa(1/0)",
            false
        );
    }

    @Test
    public void testEvaluateIsNaWithNumber() {
        this.evaluateAndValueCheck(
            "=isNa(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsNonTextWithEmptyCell() {
        this.evaluateAndValueCheck(
            "=isNonText(Z99)",
            true
        );
    }

    @Test
    public void testEvaluateIsNonTextWithError() {
        this.evaluateAndValueCheck(
            "=isNonText(1/0)",
            true
        );
    }

    @Test
    public void testEvaluateIsNonTextWithString() {
        this.evaluateAndValueCheck(
            "=isNonText(\"abc\")",
            false
        );
    }

    @Test
    public void testEvaluateIsNullWithBoolean() {
        this.evaluateAndValueCheck(
            "=isNull(true)",
            false
        );
    }

    @Test
    public void testEvaluateIsNullWithErrorDivideByZero() {
        this.evaluateAndValueCheck(
            "=isNull(1/0)",
            false
        );
    }

    @Test
    public void testEvaluateIsNullWithNullValue() {
        this.evaluateAndValueCheck(
            "=isNull(null())",
            true
        );
    }

    @Test
    public void testEvaluateIsNullWithNumber() {
        this.evaluateAndValueCheck(
            "=isNull(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsNullWithReference() {
        this.evaluateAndValueCheck(
            "=isNull(A2)",
            false
        );
    }

    @Test
    public void testEvaluateIsNullWithText() {
        this.evaluateAndValueCheck(
            "=isNull(\"Abc\")",
            false
        );
    }

    @Test
    public void testEvaluateIsNumberWithNonNumberString() {
        this.evaluateAndValueCheck(
            "=isNumber(\"ABC\")",
            false
        );
    }

    @Test
    public void testEvaluateIsNumberWithNumber() {
        this.evaluateAndValueCheck(
            "=isNumber(2)",
            true
        );
    }

    @Test
    public void testEvaluateIsOddWithEvenNumber() {
        this.evaluateAndValueCheck(
            "=isOdd(2)",
            false
        );
    }

    @Test
    public void testEvaluateIsOddWithOddNumber() {
        this.evaluateAndValueCheck(
            "=isOdd(1)",
            true
        );
    }

    @Test
    public void testEvaluateIsoWeekNum() {
        this.evaluateAndValueCheck(
            "=isoWeekNum(date(1999,12,31))",
            EXPRESSION_NUMBER_KIND.create(52)
        );
    }

    @Test
    public void testEvaluateIsRefWithNull() {
        this.evaluateAndValueCheck(
            "=isRef(nullValue())",
            false
        );
    }

    @Test
    public void testEvaluateIsRefWithNumber() {
        this.evaluateAndValueCheck(
            "=isRef(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsRefWithCellReference() {
        this.evaluateAndValueCheck(
            "=isRef(A2)",
            true
        );
    }

    @Test
    public void testEvaluateIsRefWithStringWithCellReference() {
        this.evaluateAndValueCheck(
            "=isRef(\"A1\")",
            false
        );
    }

    @Test
    public void testEvaluateIsRefWithCellUnknownLabel() {
        this.evaluateAndValueCheck(
            "=isRef(UnknownLabel)",
            true
        );
    }

    @Test
    public void testEvaluateIsTextWithError() {
        this.evaluateAndValueCheck(
            "=isText(1/0)",
            false
        );
    }

    @Test
    public void testEvaluateIsTextWithNumber() {
        this.evaluateAndValueCheck(
            "=isText(123)",
            false
        );
    }

    @Test
    public void testEvaluateIsTextWithEmptyString() {
        this.evaluateAndValueCheck(
            "=isText(\"\")",
            true
        );
    }

    @Test
    public void testEvaluateIsTextWithString() {
        this.evaluateAndValueCheck(
            "=isText(\"abc\")",
            true
        );
    }

    @Test
    public void testEvaluateJsonWithString() {
        this.evaluateAndValueCheck(
            "=json(\"[true, 1, {}]\")",
            JsonNode.array()
                .appendChild(
                    JsonNode.booleanNode(true)
                ).appendChild(
                    JsonNode.number(1)
                ).appendChild(
                    JsonNode.object()
                )
        );
    }

    @Test
    public void testEvaluateJsonPointer() {
        this.evaluateAndValueCheck(
            "=jsonPointer(\"/hello-json-pointer\")",
            JsonPointer.parse("/hello-json-pointer")
        );
    }

    @Test
    public void testEvaluateJsonPointerEvalWithEmptyJsonObject() {
        this.evaluateAndValueCheck(
            "=jsonPointerEval(\"/hello\", \"{}\")",
            null
        );
    }

    @Test
    public void testEvaluateJsonPointerEvalWithArray() {
        this.evaluateAndValueCheck(
            "=jsonPointerEval(\"/1\", \"[\"\"abc\"\", \"\"xyz\"\"]\")",
            JsonNode.string("xyz")
        );
    }

    // json("{}")
    @Test
    public void testEvaluateJsonPointerEvalWithJsonObject() {
        this.evaluateAndValueCheck(
            "=jsonPointerEval(\"/hello\", \"{ \"\"hello\"\": \"\"world123\"\" }\")",
            JsonNode.string("world123")
        );
    }

    @Test
    public void testEvaluateJsonSelector() {
        this.evaluateAndValueCheck(
            "=jsonSelector(\"/hello-json-selector\")",
            JsonSelector.parse("/hello-json-selector")
        );
    }

    @Test
    public void testEvaluateJsonSelectorEval() {
        this.evaluateAndPrintedCheck(
            "=jsonSelectorEval(\"/hello\", \"{ \"\"hello\"\": \"\"world123\"\" }\")",
            Lists.of(
                JsonNode.string("world123")
            ),
            ""
        );
    }

    @Test
    public void testEvaluateJsonSelectorEval2() {
        this.evaluateAndPrintedCheck(
            "=jsonSelectorEval(\"/hello/hello2\", \"{ \"\"hello\"\": { \"\"hello2\"\": \"\"world123\"\" } }\")",
            Lists.of(
                JsonNode.string("world123")
            ),
            ""
        );
    }

    @Test
    public void testEvaluateJsonTextWithJson() {
        this.evaluateAndValueCheck(
            "=jsonText(json(\"{}\"))",
            MultiLineText.EMPTY.setText("{}")
        );
    }

    @Test
    public void testEvaluateJsonTextWithString() {
        this.evaluateAndValueCheck(
            "=jsonText(\"Hello World\")",
            MultiLineText.EMPTY.setText("\"Hello World\"")
        );
    }

    @Test
    public void testEvaluateLambdaWithParameters() {
        this.evaluateAndValueCheck(
            "=lambda(x,y,x*y)(10,20)",
            EXPRESSION_NUMBER_KIND.create(10 * 20)
        );
    }

    @Test
    public void testEvaluateLAMBDAWithParameters() {
        this.evaluateAndValueCheck(
            "=LAMBDA(x,y,z,x*y*z)(20,30, 40)",
            EXPRESSION_NUMBER_KIND.create(20 * 30 * 40)
        );
    }

    @Test
    public void testEvaluateLambdaWithParametersAndCellReference() {
        this.evaluateAndValueCheck(
            "=lambda(x,y,x*y*b2)(10,20)",
            Maps.of("b2", "30"),
            EXPRESSION_NUMBER_KIND.create(10 * 20 * 30)
        );
    }

    // https://www.microsoft.com/en-us/research/blog/lambda-the-ultimatae-excel-worksheet-function/

    @Test
    public void testEvaluateLambdaWithParametersLet() {
        this.evaluateAndValueCheck(
            "=lambda(x,y,    Let(xs, x*x, ys, y*y, xs+ys))(3, 4)",
            EXPRESSION_NUMBER_KIND.create(25)
        );
    }

    @Test
    public void testEvaluateLambdaWithParametersLet2() {
        this.evaluateAndValueCheck(
            "=lambda(x,y,    Let(xs, x*x, ys, y*y, sqrt(xs+ys)))(3, 4)",
            EXPRESSION_NUMBER_KIND.create(5)
        );
    }

    @Test
    public void testEvaluateLeftMissingCellReference() {
        this.evaluateAndValueCheck(
            "=left(Z99)",
            SpreadsheetErrorKind.VALUE.spreadsheetError()
        );
    }

    @Test
    public void testEvaluateLeft() {
        this.evaluateAndValueCheck(
            "=left(\"abc\")",
            "a"
        );
    }

    @Test
    public void testEvaluateLeft2() {
        this.evaluateAndValueCheck(
            "=left(\"abc\", 2)",
            "ab"
        );
    }

    @Test
    public void testEvaluateLenWithNull() {
        this.evaluateAndValueCheck(
            "=len(null())",
            this.metadataWithStrangeNumberFormatPattern(),
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateLenWithNumber() {
        this.evaluateAndValueCheck(
            "=len(1.23)",
            this.metadataWithStrangeNumberFormatPattern(),
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateLenWithString() {
        this.evaluateAndValueCheck(
            "=len(\"hello\")",
            this.metadataWithStrangeNumberFormatPattern(),
            EXPRESSION_NUMBER_KIND.create(5)
        );
    }

    @Test
    public void testEvaluateLetOnlyStringLiteral() {
        this.evaluateAndValueCheck(
            "=let(\"hello\")",
            "hello"
        );
    }

    @Test
    public void testEvaluateLetWithBackReferences() {
        this.evaluateAndValueCheck(
            "=let(x, 2, x * 3)",
            EXPRESSION_NUMBER_KIND.create(2 * 3)
        );
    }

    @Test
    public void testEvaluateLetWithBackReferences2() {
        this.evaluateAndValueCheck(
            "=let(x, 2, y, 3, x * y * x * y)",
            EXPRESSION_NUMBER_KIND.create(2 * 3 * 2 * 3)
        );
    }

    @Test
    public void testEvaluateListWithNoArguments() {
        this.evaluateAndPrintedCheck(
            "=list()",
            Lists.empty(),
            "" // expectedPrinted
        );
    }

    @Test
    public void testEvaluateList() {
        this.evaluateAndPrintedCheck(
            "=list(TRUE, 2, \"Cat\")",
            Lists.of(
                Boolean.TRUE,
                EXPRESSION_NUMBER_KIND.create(2),
                "Cat"
            ),
            "" // expectedPrinted
        );
    }

    @Test
    public void testEvaluateListNonNull() {
        this.evaluateAndPrintedCheck(
            "=listNonNull(TRUE, 2, null(), \"Cat\")",
            Lists.of(
                Boolean.TRUE,
                EXPRESSION_NUMBER_KIND.create(2),
                "Cat"
            ),
            "" // expectedPrinted
        );
    }

    private final static EmailAddress STORAGE_LIST_USER = EmailAddress.parse("storageList@example.com");

    private final static StorageValueInfoList STORAGE_VALUE_INFO_LIST = StorageValueInfoList.EMPTY.concat(
        StorageValueInfo.with(
            StoragePath.parse("/path1/file2.txt"),
            AuditInfo.create(
                STORAGE_LIST_USER,
                HAS_NOW.now()
            )
        )
    );

    @Test
    public void testEvaluateListStorage() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(STORAGE_LIST_USER)
        );

        this.evaluateAndPrintedCheck(
            "=listStorage(\"/path1/\")",
            storageEnvironmentContext,
            STORAGE_VALUE_INFO_LIST, // expected value
            "" // printed
        );
    }

    @Test
    public void testEvaluateLnWithNumber() {
        this.evaluateAndValueCheck(
            "=ln(2)",
            EXPRESSION_NUMBER_KIND.create(0.6931472)
        );
    }

    @Test
    public void testEvaluateLnWithString() {
        this.evaluateAndValueCheck(
            "=ln(\"2\")",
            EXPRESSION_NUMBER_KIND.create(0.6931472)
        );
    }

    @Test
    public void testEvaluateLoadSpreadsheetMetadataWithUnknownSpreadsheetId() {
        this.evaluateAndValueCheck(
            "=loadSpreadsheetMetadata(\"404\")",
            null
        );
    }

    @Test
    public void testEvaluateLoadSpreadsheetMetadataWithSpreadsheetId() {
        this.evaluateAndPrintedCheck(
            "=loadSpreadsheetMetadata(\"123\")",
            this.metadata()
                .set(
                    SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                    SPREADSHEET_ID
                ), // expected value
            "" // expected printed
        );
    }

    @Test
    public void testEvaluateLocale() {
        this.evaluateAndValueCheck(
            "=locale(\"en-AU\")",
            LOCALE
        );
    }

    @Test
    public void testEvaluateLocale2() {
        this.evaluateAndValueCheck(
            "=locale(\"en-NZ\")",
            DIFFERENT_LOCALE
        );
    }

    @Test
    public void testEvaluateLocaleLanguageTag() {
        this.evaluateAndValueCheck(
            "=localeLanguageTag(\"en-AU\")",
            LocaleLanguageTag.parse("en-AU")
        );
    }

    @Test
    public void testEvaluateLocaleLanguageTag2() {
        this.evaluateAndValueCheck(
            "=localeLanguageTag(\"en-NZ\")",
            LocaleLanguageTag.parse("en-NZ")
        );
    }

    @Test
    public void testEvaluateLogWIthNumbers() {
        this.evaluateAndValueCheck(
            "=log(3, 2)",
            EXPRESSION_NUMBER_KIND.create(1.584962)
        );
    }

    @Test
    public void testEvaluateLogWithStrings() {
        this.evaluateAndValueCheck(
            "=log(\"3\", \"2\")",
            EXPRESSION_NUMBER_KIND.create(1.584962)
        );
    }

    @Test
    public void testEvaluateLog10WithNumber() {
        this.evaluateAndValueCheck(
            "=log10(100)",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateLog10WithStrings() {
        this.evaluateAndValueCheck(
            "=log10(\"100\")",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateLoggingLevelWithoutParameters() {
        this.evaluateAndValueCheck(
            "=loggingLevel()",
            LOGGING_LEVEL
        );
    }

    @Test
    public void testEvaluateLoggingLevelWithDebugString() {
        this.evaluateAndValueCheck(
            "=loggingLevel(\"DEBUG\")",
            LoggingLevel.DEBUG
        );
    }

    @Test
    public void testEvaluateLoggingLevelWithInfoString() {
        this.evaluateAndValueCheck(
            "=loggingLevel(\"INFO\")",
            LoggingLevel.INFO
        );
    }

    @Test
    public void testEvaluateLogError() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.ERROR);

        this.evaluateAndPrintedCheck(
            "=logError(\"error-message-111\")",
            null, // input
            spreadsheetEnvironmentContext,
            HasSpreadsheetCell.NO_SPREADSHEET_CELL,
            (Object) null, // expected value
            "", // output
            "ERROR error-message-111\n" // error
        );
    }

    @Test
    public void testEvaluateLogInfoEnabled() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.INFO);

        this.evaluateAndPrintedCheck(
            "=logInfo(\"info-message-111\")",
            spreadsheetEnvironmentContext,
            (Object) null, // expected value
            "INFO info-message-111\n" // output
        );
    }

    @Test
    public void testEvaluateLogMessageWithDebugDisabled() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.INFO);

        this.evaluateAndPrintedCheck(
            "=logMessage(\"DEBUG\", \"debug-message-111\")",
            spreadsheetEnvironmentContext,
            (Object) null, // expected value
            "" // output
        );
    }

    @Test
    public void testEvaluateLogMessageWithDebugEnabled() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.DEBUG);

        this.evaluateAndPrintedCheck(
            "=logMessage(\"DEBUG\", \"debug-message-111\")",
            spreadsheetEnvironmentContext,
            (Object) null, // expected value
            "DEBUG environmentValue currentWorkingDirectory change null to /current1/working2/directory3\n" +
                "DEBUG environmentValue homeDirectory change null to /users/user123@example.com\n" +
                "DEBUG environmentValue serverUrl change null to https://example.com\n" +
                "DEBUG environmentValue terminalId change null to 1\n" +
                "DEBUG environmentValue spreadsheetId change null to 123\n" +
                "DEBUG debug-message-111\n" // output
        );
    }

    @Test
    public void testEvaluateLogMessageWithErrorEnabled() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.ERROR);

        this.evaluateAndPrintedCheck(
            "=logMessage(\"ERROR\", \"error-message-111\")",
            null, // input
            spreadsheetEnvironmentContext,
            HasSpreadsheetCell.NO_SPREADSHEET_CELL,
            (Object) null, // expected value
            null, // output
            "ERROR error-message-111" + LINE_ENDING// error
        );
    }

    @Test
    public void testEvaluateLogWarn() {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setLoggingLevel(LoggingLevel.WARN);

        this.evaluateAndPrintedCheck(
            "=logWarn(\"warn-message-111\")",
            spreadsheetEnvironmentContext,
            (Object) null, // expected value
            "WARN warn-message-111\n" // output
        );
    }

    @Test
    public void testEvaluateLowerWithNumber() {
        this.evaluateAndValueCheck(
            "=lower(1.25)",
            this.metadataWithStrangeNumberFormatPattern(),
            "1.25"
        );
    }

    @Test
    public void testEvaluateLowerWithString() {
        this.evaluateAndValueCheck(
            "=lower(\"ABCxyz\")",
            this.metadataWithStrangeNumberFormatPattern(),
            "abcxyz"
        );
    }

    @Test
    public void testEvaluateMarginWithString() {
        final Margin margin = Margin.parse("1px");

        this.evaluateAndValueCheck(
            "=margin(\"@\")"
                .replace("@", margin.text()),
            margin
        );
    }

    @Test
    public void testEvaluateMax() {
        this.evaluateAndValueCheck(
            "=max(1,20,300,B1:D1)",
            Maps.of(
                "B1", "1000",
                "C1", "2000",
                "D1", "9999"
            ),
            EXPRESSION_NUMBER_KIND.create(9999)
        );
    }

    @Test
    public void testEvaluateMaxIf() {
        this.evaluateAndValueCheck(
            "=maxIf(A2:A4, \">=19\")",
            Maps.of(
                "A2", "=1",
                "A3", "=20",
                "A4", "=\"400\""
            ),
            EXPRESSION_NUMBER_KIND.create(400)
        );
    }

    @Test
    public void testEvaluateMemoryStorage() {
        this.evaluateAndValueCheck(
            "=memoryStorage()",
            SpreadsheetStorages.treeMapStore()
        );
    }

    @Test
    public void testEvaluateMergeStyleWithStringAndString() {
        this.evaluateAndValueCheck(
            "=mergeStyle(\"background-color:#111;\",\"color:#222;\")",
            TextStyle.parse("background-color: #111; color: #222;")
        );
    }

    @Test
    public void testEvaluateMergeStyleWithTextNodeAndString() {
        this.evaluateAndValueCheck(
            "=mergeStyle(styledText(\"HelloText123\",\"background-color:#111;\"),\"color:#222;\")",
            TextNode.text("HelloText123")
                .setTextStyle(
                    TextStyle.parse("background-color: #111; color: #222;")
                )
        );
    }

    @Test
    public void testEvaluateMergeStyleAndStyledText() {
        this.evaluateAndValueCheck(
            "=styledText(\"HelloText123\", mergeStyle(\"color:#111;\",\"text-align:left\"))",
            TextNode.text("HelloText123")
                .setTextStyle(
                    TextStyle.parse("color: #111; text-align: left;")
                )
        );
    }

    @Test
    public void testEvaluateMid() {
        this.evaluateAndValueCheck(
            "=mid(\"apple\", 2, 3)",
            "ppl"
        );
    }

    @Test
    public void testEvaluateMin() {
        this.evaluateAndValueCheck(
            "=min(1,20,300,B1:D1)",
            Maps.of(
                "B1", "1000",
                "C1", "2000",
                "D1", "-999"
            ),
            EXPRESSION_NUMBER_KIND.create(-999)
        );
    }

    @Test
    public void testEvaluateMinIf() {
        this.evaluateAndValueCheck(
            "=minIf(A2:A4, \">=19\")",
            Maps.of(
                "A2", "=1",
                "A3", "=20",
                "A4", "=\"400\""
            ),
            EXPRESSION_NUMBER_KIND.create(20)
        );
    }

    @Test
    public void testEvaluateMinute() {
        this.evaluateAndValueCheck(
            "=minute(time(12, 58, 59))",
            EXPRESSION_NUMBER_KIND.create(58)
        );
    }

    @Test
    public void testEvaluateMixColorWithColorColorNumber() {
        this.evaluateAndValueCheck(
            "=mixColor(color(\"#111\"), color(\"#222\"), 0.5)",
            Color.parse("#111")
                .mix(
                    Color.parse("#222"),
                    0.5f
                )
        );
    }

    @Test
    public void testEvaluateModWithNumbers() {
        this.evaluateAndValueCheck(
            "=mod(5, 3)",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateModWithStrings() {
        this.evaluateAndValueCheck(
            "=mod(\"5\", \"3\")",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateMonth() {
        this.evaluateAndValueCheck(
            "=month(date(1999, 12, 31))",
            EXPRESSION_NUMBER_KIND.create(12)
        );
    }

    @Test
    public void testEvaluateMountStorage() {
        final SpreadsheetEngineContext context = this.evaluateAndPrintedCheck(
            "=mountStorage(\"/mount2/\", memoryStorage())",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            null, // expected value
            "" // printed
        );

        this.storageMountPointsAndCheck(
            context,
            StorageMountPoint.with(
                StoragePath.ROOT,
                SpreadsheetStorages.treeMapStore()
            ),
            StorageMountPoint.with(
                MOUNT_POINT,
                SpreadsheetStorages.treeMapStore()
            ),
            StorageMountPoint.with(
                StoragePath.parse("/mount2/"),
                SpreadsheetStorages.treeMapStore()
            )
        );
    }

    @Test
    public void testEvaluateMountPoints() {
        this.evaluateAndPrintedCheck(
            "=mountPoints()",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            Lists.of(
                StorageMountPoint.with(
                    StoragePath.ROOT,
                    SpreadsheetStorages.treeMapStore()
                ),
                StorageMountPoint.with(
                    MOUNT_POINT,
                    SpreadsheetStorages.treeMapStore()
                )
            ), //
            "" // printed
        );
    }

    @Test
    public void testEvaluateNextEmptyColumn() {
        this.evaluateAndValueCheck(
            "=nextEmptyColumn(\"2\")",
            SpreadsheetSelection.parseColumn("A")
        );
    }

    @Test
    public void testEvaluateNextEmptyRow() {
        this.evaluateAndValueCheck(
            "=nextEmptyRow(\"A\")",
            SpreadsheetSelection.parseRow("2")
        );
    }

    @Test
    public void testEvaluateNotFalse() {
        this.evaluateAndValueCheck(
            "=not(false())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateNotTrue() {
        this.evaluateAndValueCheck(
            "=not(true())",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateNotZero() {
        this.evaluateAndValueCheck(
            "=not(0)",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateNotZeroWithString() {
        this.evaluateAndValueCheck(
            "=not(\"0\")",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateNow() {
        this.evaluateAndValueCheck(
            "=now()",
            HAS_NOW.now()
        );
    }

    @Test
    public void testEvaluateNumberValue() {
        this.evaluateAndValueCheck(
            "=numberValue(\"1234.5\")",
            EXPRESSION_NUMBER_KIND.create(1234.5)
        );
    }

    @Test
    public void testEvaluateNumberValueWithCustomDecimalSeparatorAndGroupSeparator() {
        this.evaluateAndValueCheck(
            "=numberValue(\"1G234D5\", \"D\", \"G\")",
            EXPRESSION_NUMBER_KIND.create(1234.5)
        );
    }

    @Test
    public void testEvaluateOct2Bin() {
        this.evaluateAndValueCheck(
            "=oct2bin(\"34\")",
            "11100"
        );
    }

    @Test
    public void testEvaluateOct2Dec() {
        this.evaluateAndValueCheck(
            "=oct2dec(\"34\")",
            "28"
        );
    }

    @Test
    public void testEvaluateOct2Hex() {
        this.evaluateAndValueCheck(
            "=oct2hex(\"34\")",
            "1c"
        );
    }

    @Test
    public void testEvaluateOddWithNumber() {
        this.evaluateAndValueCheck(
            "=odd(12.3)",
            EXPRESSION_NUMBER_KIND.create(13)
        );
    }

    @Test
    public void testEvaluateOddWithString() {
        this.evaluateAndValueCheck(
            "=odd(\"12.3\")",
            EXPRESSION_NUMBER_KIND.create(13)
        );
    }

    @Test
    public void testEvaluateOffset() {
        this.evaluateAndValueCheck(
            "=offset(B2,1,2,3,3)",
            SpreadsheetSelection.parseCellRange("D3:F5")
        );
    }

    @Test
    public void testEvaluateOrTrueTrueTrue() {
        this.evaluateAndValueCheck(
            "=or(true(), true(), true())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateOrFalseFalseTrue() {
        this.evaluateAndValueCheck(
            "=or(false(), false(), true())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateOrFalseFalseFalseFalse() {
        this.evaluateAndValueCheck(
            "=or(false(), false(), false(), false())",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateOrFalseFalseFalseFalseStringLiterals() {
        this.evaluateAndValueCheck(
            "=or(\"false\", \"false\", \"false\", \"false\")",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluatePaddingWithString() {
        final Padding padding = Padding.parse("1px");

        this.evaluateAndValueCheck(
            "=padding(\"@\")"
                .replace("@", padding.text()),
            padding
        );
    }
    
    @Test
    public void testEvaluatePi() {
        this.evaluateAndValueCheck(
            "=pi()",
            EXPRESSION_NUMBER_KIND.create(3.141593)
        );
    }

    @Test
    public void testEvaluatePrint() {
        this.evaluateAndPrintedCheck(
            "=print(\"Hello World\")",
            "Hello World" // no EOL!!!
        );
    }

    @Test
    public void testEvaluatePrintln() {
        this.evaluateAndPrintedCheck(
            "=println(\"Hello World\")",
            "Hello World\n"
        );
    }

    @Test
    public void testEvaluatePrintlnLoadSpreadsheetMetadata() {
        this.evaluateAndPrintedCheck(
            "=println(loadSpreadsheetMetadata(\"123\"))",
            "{\n" +
                "  \"spreadsheetId\": \"123\",\n" +
                "  \"auditInfo\": {\n" +
                "    \"createdBy\": \"user123@example.com\",\n" +
                "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\n" +
                "    \"modifiedBy\": \"user123@example.com\",\n" +
                "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\n" +
                "  },\n" +
                "  \"cellCharacterWidth\": 1,\n" +
                "  \"comparators\": \"\",\n" +
                "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\n" +
                "  \"currency\": \"AUD\",\n" +
                "  \"dateFormatter\": \"date dddd, d mmmm yyyy\",\n" +
                "  \"dateOffset\": \"-24107\",\n" +
                "  \"dateParser\": \"date dddd, d mmmm yyyy;dddd, d mmmm yy;dddd, d mmmm;d mmmm yyyy;d mmmm yy;d mmmm;d mmm yyyy;d mmm yy;d mmm;d/m/yy;d/m/yyyy;d/m\",\n" +
                "  \"dateTimeFormatter\": \"date-time dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM\",\n" +
                "  \"dateTimeParser\": \"date-time dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM;dddd, d mmmm yy \\\\a\\\\t h:mm:ss AM/PM;dddd, d mmmm yy \\\\a\\\\t h:mm:ss;dddd, d mmmm yy \\\\a\\\\t h:mm AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss.0 AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss.0;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss;dddd, d mmmm yyyy \\\\a\\\\t h:mm AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm;dddd, d mmmm yyyy, h:mm:ss AM/PM;dddd, d mmmm yy, h:mm:ss AM/PM;dddd, d mmmm yy, h:mm:ss;dddd, d mmmm yy, h:mm AM/PM;dddd, d mmmm yyyy, h:mm:ss.0 AM/PM;dddd, d mmmm yyyy, h:mm:ss.0;dddd, d mmmm yyyy, h:mm:ss;dddd, d mmmm yyyy, h:mm AM/PM;dddd, d mmmm yyyy, h:mm;dddd, d mmmm yy, h:mm;d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM;d mmmm yy \\\\a\\\\t h:mm:ss AM/PM;d mmmm yy \\\\a\\\\t h:mm:ss;d mmmm yy \\\\a\\\\t h:mm AM/PM;d mmmm yyyy \\\\a\\\\t h:mm:ss.0 AM/PM;d mmmm yyyy \\\\a\\\\t h:mm:ss.0;d mmmm yyyy \\\\a\\\\t h:mm:ss;d mmmm yyyy \\\\a\\\\t h:mm AM/PM;d mmmm yyyy \\\\a\\\\t h:mm;d mmmm yyyy, h:mm:ss AM/PM;d mmmm yy, h:mm:ss AM/PM;d mmmm yy, h:mm:ss;d mmmm yy, h:mm AM/PM;d mmmm yyyy, h:mm:ss.0 AM/PM;d mmmm yyyy, h:mm:ss.0;d mmmm yyyy, h:mm:ss;d mmmm yyyy, h:mm AM/PM;d mmmm yyyy, h:mm;d mmmm yy, h:mm;d mmm yyyy, h:mm:ss AM/PM;d mmm yy, h:mm:ss AM/PM;d mmm yy, h:mm:ss;d mmm yy, h:mm AM/PM;d mmm yyyy, h:mm:ss.0 AM/PM;d mmm yyyy, h:mm:ss.0;d mmm yyyy, h:mm:ss;d mmm yyyy, h:mm AM/PM;d mmm yyyy, h:mm;d mmm yy, h:mm;d/m/yy, h:mm:ss AM/PM;d/m/yy, h:mm:ss;d/m/yy, h:mm AM/PM;d/m/yyyy, h:mm:ss AM/PM;d/m/yyyy, h:mm:ss.0 AM/PM;d/m/yyyy, h:mm:ss.0;d/m/yyyy, h:mm:ss;d/m/yyyy, h:mm AM/PM;d/m/yy, h:mm:ss.0;d/m/yy, h:mm;d/m/yyyy, h:mm\",\n" +
                "  \"dateTimeSymbols\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"decimalNumberDigitCount\": 9,\n" +
                "  \"decimalNumberSymbols\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"defaultYear\": 20,\n" +
                "  \"errorFormatter\": \"badge-error default-text\",\n" +
                "  \"exporters\": \"\",\n" +
                "  \"expressionNumberKind\": \"BIG_DECIMAL\",\n" +
                "  \"formatters\": \"\",\n" +
                "  \"formattingConverter\": \"collection(null-to-number, simple, text, number, date-time, value, boolean, error-throwing, color, expression, environment, locale, plugins, properties, spreadsheet-metadata, style, text-node, template, net, optional-to, collection-to)\",\n" +
                "  \"formHandlers\": \"\",\n" +
                "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                "  \"formulaFunctions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\n" +
                "  \"functions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\n" +
                "  \"importers\": \"\",\n" +
                "  \"locale\": \"en-AU\",\n" +
                "  \"numberFormatter\": \"number #.###\",\n" +
                "  \"numberParser\": \"number #,##0.###;#,##0\",\n" +
                "  \"parsers\": \"\",\n" +
                "  \"precision\": 7,\n" +
                "  \"roundingMode\": \"HALF_UP\",\n" +
                "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\n" +
                "  \"scriptingFunctions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\n" +
                "  \"spreadsheetName\": \"SpreadsheetName456\",\n" +
                "  \"style\": \"height: 50px; width: 50px\",\n" +
                "  \"textFormatter\": \"text @@\",\n" +
                "  \"timeFormatter\": \"time h:mm:ss AM/PM\",\n" +
                "  \"timeParser\": \"time h:mm:ss AM/PM;h:mm:ss;h:mm:ss.0;h:mm AM/PM;h:mm\",\n" +
                "  \"twoDigitYear\": 20,\n" +
                "  \"validationConverter\": \"simple\",\n" +
                "  \"validators\": \"\",\n" +
                "  \"valueSeparator\": \",\"\n" +
                "}\n"
        );
    }

    @Test
    public void testEvaluatePrintlnLoadSpreadsheetMetadataWithDifferentLineEnding() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setLineEnding(DIFFERENT_LINE_ENDING);

        this.evaluateAndPrintedCheck(
            "=println(loadSpreadsheetMetadata(\"123\"))",
            storageEnvironmentContext,
            "{\r\n" +
                "  \"spreadsheetId\": \"123\",\r\n" +
                "  \"auditInfo\": {\r\n" +
                "    \"createdBy\": \"user123@example.com\",\r\n" +
                "    \"createdTimestamp\": \"1999-12-31T12:58:59\",\r\n" +
                "    \"modifiedBy\": \"user123@example.com\",\r\n" +
                "    \"modifiedTimestamp\": \"1999-12-31T12:58:59\"\r\n" +
                "  },\r\n" +
                "  \"cellCharacterWidth\": 1,\r\n" +
                "  \"comparators\": \"\",\r\n" +
                "  \"converters\": \"binary, binary-to-text, boolean, boolean-to-text, collection, collection-to, collection-to-list, color, color-to-number, csv, currency, currency-code-to-currency, currency-value-to, currency-value-to-number, date-time, date-time-symbols, decimal-number-symbols, environment, environment-to-binary, environment-to-text, error-throwing, error-to-error, error-to-number, expression, form-and-validation, format-pattern-to-string, json, json-node-to, locale, locale-to-text, logging, net, never, null-to-number, number, number-to-color, number-to-currency-value, number-to-number, number-to-text, object-to-text, optional-to, pipe-string-list, plugins, properties, properties-to-date-time-symbols, properties-to-decimal-number-symbols, properties-to-spreadsheet-metadata, properties-to-text-style, semi-colon-string-list, simple, spreadsheet-cell-set, spreadsheet-id-to-spreadsheet-metadata, spreadsheet-metadata, spreadsheet-metadata-to-text, spreadsheet-selection, spreadsheet-selection-to-spreadsheet-selection, spreadsheet-selection-to-text, storage, storage-binary-to-storage-value-binary, storage-binary-to-storage-value-csv, storage-binary-to-storage-value-environment, storage-binary-to-storage-value-expression, storage-binary-to-storage-value-json, storage-binary-to-storage-value-pipe-string-list, storage-binary-to-storage-value-properties, storage-binary-to-storage-value-semi-colon-string-list, storage-binary-to-storage-value-tsv, storage-binary-to-storage-value-txt, storage-value-info-list-to-text, storage-value-to-storage-binary-binary, storage-value-to-storage-binary-csv, storage-value-to-storage-binary-environment, storage-value-to-storage-binary-expression, storage-value-to-storage-binary-json, storage-value-to-storage-binary-pipe-string-list, storage-value-to-storage-binary-properties, storage-value-to-storage-binary-semi-colon-string-list, storage-value-to-storage-binary-tsv, storage-value-to-storage-binary-txt, style, system, template, text, text-node, text-to-binary, text-to-boolean-list, text-to-border, text-to-charset, text-to-color, text-to-converter-selector, text-to-csv-string-list, text-to-currency, text-to-currency-code, text-to-currency-exchange-rater-selector, text-to-currency-value, text-to-date-list, text-to-date-time-list, text-to-email-address, text-to-environment, text-to-environment-value-name, text-to-error, text-to-expression, text-to-expression-function-selector, text-to-flag, text-to-form-name, text-to-has-host-address, text-to-host-address, text-to-indentation, text-to-json-node, text-to-json-pointer, text-to-json-selector, text-to-line-ending, text-to-locale, text-to-locale-language-tag, text-to-logging-level, text-to-margin, text-to-media-type, text-to-number-list, text-to-object, text-to-padding, text-to-path, text-to-pipe-string-list, text-to-properties, text-to-semi-colon-string-list, text-to-spreadsheet-comparator-selector, text-to-spreadsheet-formatter-selector, text-to-spreadsheet-id, text-to-spreadsheet-metadata, text-to-spreadsheet-metadata-color, text-to-spreadsheet-metadata-property-name, text-to-spreadsheet-name, text-to-spreadsheet-parser-selector, text-to-spreadsheet-selection, text-to-spreadsheet-text, text-to-storage-path, text-to-string-list, text-to-template-value-name, text-to-text, text-to-text-node, text-to-text-style, text-to-text-style-property-name, text-to-time-list, text-to-tsv-string-list, text-to-url, text-to-url-fragment, text-to-url-query-string, text-to-validation-error, text-to-validator-selector, text-to-value-type, text-to-web-color-name, text-to-zone-offset, to-binary, to-boolean, to-color, to-color-properties, to-csv-string-list, to-currency, to-currency-code, to-currency-value, to-date-time-symbols, to-decimal-number-symbols, to-environment, to-expression, to-formatter-selector, to-has-host-address, to-host-address, to-json-node, to-locale, to-locale-language-tag, to-multi-line-text, to-number, to-parser-selector, to-pipe-string-list, to-properties, to-semi-colon-string-list, to-spreadsheet-id, to-spreadsheet-selection, to-style, to-styleable, to-text, to-text-node, to-tsv-string-list, to-validation-checkbox, to-validation-choice, to-validation-choice-list, to-validation-error-list, to-validator-selector, to-value, to-value-type, tsv, url, url-to-hyperlink, url-to-image, value\",\r\n" +
                "  \"currency\": \"AUD\",\r\n" +
                "  \"dateFormatter\": \"date dddd, d mmmm yyyy\",\r\n" +
                "  \"dateOffset\": \"-24107\",\r\n" +
                "  \"dateParser\": \"date dddd, d mmmm yyyy;dddd, d mmmm yy;dddd, d mmmm;d mmmm yyyy;d mmmm yy;d mmmm;d mmm yyyy;d mmm yy;d mmm;d/m/yy;d/m/yyyy;d/m\",\r\n" +
                "  \"dateTimeFormatter\": \"date-time dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM\",\r\n" +
                "  \"dateTimeParser\": \"date-time dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM;dddd, d mmmm yy \\\\a\\\\t h:mm:ss AM/PM;dddd, d mmmm yy \\\\a\\\\t h:mm:ss;dddd, d mmmm yy \\\\a\\\\t h:mm AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss.0 AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss.0;dddd, d mmmm yyyy \\\\a\\\\t h:mm:ss;dddd, d mmmm yyyy \\\\a\\\\t h:mm AM/PM;dddd, d mmmm yyyy \\\\a\\\\t h:mm;dddd, d mmmm yyyy, h:mm:ss AM/PM;dddd, d mmmm yy, h:mm:ss AM/PM;dddd, d mmmm yy, h:mm:ss;dddd, d mmmm yy, h:mm AM/PM;dddd, d mmmm yyyy, h:mm:ss.0 AM/PM;dddd, d mmmm yyyy, h:mm:ss.0;dddd, d mmmm yyyy, h:mm:ss;dddd, d mmmm yyyy, h:mm AM/PM;dddd, d mmmm yyyy, h:mm;dddd, d mmmm yy, h:mm;d mmmm yyyy \\\\a\\\\t h:mm:ss AM/PM;d mmmm yy \\\\a\\\\t h:mm:ss AM/PM;d mmmm yy \\\\a\\\\t h:mm:ss;d mmmm yy \\\\a\\\\t h:mm AM/PM;d mmmm yyyy \\\\a\\\\t h:mm:ss.0 AM/PM;d mmmm yyyy \\\\a\\\\t h:mm:ss.0;d mmmm yyyy \\\\a\\\\t h:mm:ss;d mmmm yyyy \\\\a\\\\t h:mm AM/PM;d mmmm yyyy \\\\a\\\\t h:mm;d mmmm yyyy, h:mm:ss AM/PM;d mmmm yy, h:mm:ss AM/PM;d mmmm yy, h:mm:ss;d mmmm yy, h:mm AM/PM;d mmmm yyyy, h:mm:ss.0 AM/PM;d mmmm yyyy, h:mm:ss.0;d mmmm yyyy, h:mm:ss;d mmmm yyyy, h:mm AM/PM;d mmmm yyyy, h:mm;d mmmm yy, h:mm;d mmm yyyy, h:mm:ss AM/PM;d mmm yy, h:mm:ss AM/PM;d mmm yy, h:mm:ss;d mmm yy, h:mm AM/PM;d mmm yyyy, h:mm:ss.0 AM/PM;d mmm yyyy, h:mm:ss.0;d mmm yyyy, h:mm:ss;d mmm yyyy, h:mm AM/PM;d mmm yyyy, h:mm;d mmm yy, h:mm;d/m/yy, h:mm:ss AM/PM;d/m/yy, h:mm:ss;d/m/yy, h:mm AM/PM;d/m/yyyy, h:mm:ss AM/PM;d/m/yyyy, h:mm:ss.0 AM/PM;d/m/yyyy, h:mm:ss.0;d/m/yyyy, h:mm:ss;d/m/yyyy, h:mm AM/PM;d/m/yy, h:mm:ss.0;d/m/yy, h:mm;d/m/yyyy, h:mm\",\r\n" +
                "  \"dateTimeSymbols\": {\r\n" +
                "    \"ampms\": [\r\n" +
                "      \"am\",\r\n" +
                "      \"pm\"\r\n" +
                "    ],\r\n" +
                "    \"monthNames\": [\r\n" +
                "      \"January\",\r\n" +
                "      \"February\",\r\n" +
                "      \"March\",\r\n" +
                "      \"April\",\r\n" +
                "      \"May\",\r\n" +
                "      \"June\",\r\n" +
                "      \"July\",\r\n" +
                "      \"August\",\r\n" +
                "      \"September\",\r\n" +
                "      \"October\",\r\n" +
                "      \"November\",\r\n" +
                "      \"December\"\r\n" +
                "    ],\r\n" +
                "    \"monthNameAbbreviations\": [\r\n" +
                "      \"Jan.\",\r\n" +
                "      \"Feb.\",\r\n" +
                "      \"Mar.\",\r\n" +
                "      \"Apr.\",\r\n" +
                "      \"May\",\r\n" +
                "      \"Jun.\",\r\n" +
                "      \"Jul.\",\r\n" +
                "      \"Aug.\",\r\n" +
                "      \"Sep.\",\r\n" +
                "      \"Oct.\",\r\n" +
                "      \"Nov.\",\r\n" +
                "      \"Dec.\"\r\n" +
                "    ],\r\n" +
                "    \"weekDayNames\": [\r\n" +
                "      \"Sunday\",\r\n" +
                "      \"Monday\",\r\n" +
                "      \"Tuesday\",\r\n" +
                "      \"Wednesday\",\r\n" +
                "      \"Thursday\",\r\n" +
                "      \"Friday\",\r\n" +
                "      \"Saturday\"\r\n" +
                "    ],\r\n" +
                "    \"weekDayNameAbbreviations\": [\r\n" +
                "      \"Sun.\",\r\n" +
                "      \"Mon.\",\r\n" +
                "      \"Tue.\",\r\n" +
                "      \"Wed.\",\r\n" +
                "      \"Thu.\",\r\n" +
                "      \"Fri.\",\r\n" +
                "      \"Sat.\"\r\n" +
                "    ]\r\n" +
                "  },\r\n" +
                "  \"decimalNumberDigitCount\": 9,\r\n" +
                "  \"decimalNumberSymbols\": {\r\n" +
                "    \"negativeSign\": \"-\",\r\n" +
                "    \"positiveSign\": \"+\",\r\n" +
                "    \"zeroDigit\": \"0\",\r\n" +
                "    \"currencySymbol\": \"$\",\r\n" +
                "    \"decimalSeparator\": \".\",\r\n" +
                "    \"exponentSymbol\": \"e\",\r\n" +
                "    \"groupSeparator\": \",\",\r\n" +
                "    \"infinitySymbol\": \"∞\",\r\n" +
                "    \"monetaryDecimalSeparator\": \".\",\r\n" +
                "    \"nanSymbol\": \"NaN\",\r\n" +
                "    \"percentSymbol\": \"%\",\r\n" +
                "    \"permillSymbol\": \"‰\"\r\n" +
                "  },\r\n" +
                "  \"defaultYear\": 20,\r\n" +
                "  \"errorFormatter\": \"badge-error default-text\",\r\n" +
                "  \"exporters\": \"\",\r\n" +
                "  \"expressionNumberKind\": \"BIG_DECIMAL\",\r\n" +
                "  \"formatters\": \"\",\r\n" +
                "  \"formattingConverter\": \"collection(null-to-number, simple, text, number, date-time, value, boolean, error-throwing, color, expression, environment, locale, plugins, properties, spreadsheet-metadata, style, text-node, template, net, optional-to, collection-to)\",\r\n" +
                "  \"formHandlers\": \"\",\r\n" +
                "  \"formulaConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\r\n" +
                "  \"formulaFunctions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\r\n" +
                "  \"functions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\r\n" +
                "  \"importers\": \"\",\r\n" +
                "  \"locale\": \"en-AU\",\r\n" +
                "  \"numberFormatter\": \"number #.###\",\r\n" +
                "  \"numberParser\": \"number #,##0.###;#,##0\",\r\n" +
                "  \"parsers\": \"\",\r\n" +
                "  \"precision\": 7,\r\n" +
                "  \"roundingMode\": \"HALF_UP\",\r\n" +
                "  \"scriptingConverter\": \"collection(null-to-number, simple, boolean, number, date-time, environment, locale, value, color, expression, currency, logging, plugins, properties, spreadsheet-metadata, storage, style, text-node, template, net, binary, text, json, optional-to, collection-to, error-throwing)\",\r\n" +
                "  \"scriptingFunctions\": \"@abs, acos, address, and, asin, atan, average, averageIf, badge, base, bin2dec, bin2hex, bin2oct, bitand, bitor, bitxor, border, ceil, cell, cellCurrency, cellDateTimeSymbols, cellDecimalNumberSymbols, cellFormatter, cellFormula, cellLocale, cellOutput, cellParser, cellStyle, cellValidator, cellValue, cellValueType, char, choose, clean, code, color, column, columns, concat, cos, cosh, count, countA, countBlank, countIf, createSpreadsheetMetadata, currency, currencyCode, currencyValue, date, day, days, debug, dec2bin, dec2hex, dec2oct, decimal, degrees, deleteSpreadsheetMetadata, deleteStorage, delta, dollar, e, emailAddress, error, eval, even, exact, exit, exp, false, fileStorage, find, fixed, flag, floor, formatValue, formulatext, getAlpha, getBlue, getCharset, getCurrency, getCurrentWorkingDirectory, getDateTimeSymbols, getDecimalNumberSymbols, getEnv, getFormatter, getFormatValue, getFormulaText, getGreen, getHomeDirectory, getHost, getIndentation, getLineEnding, getLocale, getParser, getRed, getSpreadsheetMetadataValue, getStyle, getTextNode, getTimeOffset, getUser, getValidator, getValue, hex2bin, hex2dec, hex2oct, hour, hyperlink, if, ifs, image, indirect, int, invertColor, isBlank, isDate, isErr, isError, isEven, isFormula, isLogical, isNa, isNonText, isNull, isNumber, isOdd, isoweeknum, isRef, isText, json, jsonPointer, jsonPointerEval, jsonSelector, jsonSelectorEval, jsonText, lambda, left, len, let, list, listNonNull, listStorage, ln, loadSpreadsheetMetadata, locale, localeLanguageTag, log, log10, logError, loggingLevel, logInfo, logMessage, logWarn, lower, margin, max, maxIf, memoryStorage, mergeStyle, mid, min, minIf, minute, mixColor, mod, month, mountPoints, mountStorage, nextEmptyColumn, nextEmptyRow, not, now, null, numberValue, oct2bin, oct2dec, oct2hex, odd, offset, or, padding, pi, print, printEnv, println, product, proper, quotient, radians, rand, randBetween, readLine, readStorage, readStorageText, removeEnv, removeSpreadsheetMetadataValue, replace, rept, right, roman, round, roundDown, roundUp, row, rows, runScript, saveSpreadsheetMetadata, search, second, setAlpha, setBlue, setCharset, setCurrency, setCurrentWorkingDirectory, setEnv, setGreen, setHomeDirectory, setHost, setIndentation, setLineEnding, setLocale, setRed, setSpreadsheetMetadataValue, setStyle, setText, setTimeOffset, setUser, shell, sign, sin, sinh, spreadsheetUrl, sqrt, style, styledText, styleGet, styleRemove, styleRemoveIf, styleReplaceIf, styleSet, substitute, sum, sumIf, sumIfs, switch, t, tan, tanh, template, text, textJoin, textMatch, time, today, toGray, toHslColor, toHsvColor, toRgbColor, toRgbHexString, toWebColorName, treeText, trim, true, trunc, type, unichar, unicode, unmountStorage, upper, url, validationChoiceList, validationError, validationErrorIf, validationValue, value, valueType, weekday, weeknum, writeStorage, writeStorageText, xor, year\",\r\n" +
                "  \"spreadsheetName\": \"SpreadsheetName456\",\r\n" +
                "  \"style\": \"height: 50px; width: 50px\",\r\n" +
                "  \"textFormatter\": \"text @@\",\r\n" +
                "  \"timeFormatter\": \"time h:mm:ss AM/PM\",\r\n" +
                "  \"timeParser\": \"time h:mm:ss AM/PM;h:mm:ss;h:mm:ss.0;h:mm AM/PM;h:mm\",\r\n" +
                "  \"twoDigitYear\": 20,\r\n" +
                "  \"validationConverter\": \"simple\",\r\n" +
                "  \"validators\": \"\",\r\n" +
                "  \"valueSeparator\": \",\"\r\n" +
                "}\n" // watch out NL not CRLN
        );
    }

    @Test
    public void testEvaluateProductWithNumbers() {
        this.evaluateAndValueCheck(
            "=product(2, 5)",
            EXPRESSION_NUMBER_KIND.create(10)
        );
    }

    @Test
    public void testEvaluateProductWithStrings() {
        this.evaluateAndValueCheck(
            "=product(\"2\", \"5\")",
            EXPRESSION_NUMBER_KIND.create(10)
        );
    }

    @Test
    public void testEvaluateProper() {
        this.evaluateAndValueCheck(
            "=proper(\"apple\")",
            "Apple"
        );
    }

    @Test
    public void testEvaluateProper2() {
        this.evaluateAndValueCheck(
            "=proper(\"apple, pears\")",
            "Apple, Pears"
        );
    }

    @Test
    public void testEvaluateQuotientWithNumbers() {
        this.evaluateAndValueCheck(
            "=quotient(12, 3)",
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateQuotientWithStrings() {
        this.evaluateAndValueCheck(
            "=quotient(\"12\", \"3\")",
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateRadiansWithNumber() {
        this.evaluateAndValueCheck(
            "=radians(90)",
            EXPRESSION_NUMBER_KIND.create(1.5707961)
        );
    }

    @Test
    public void testEvaluateRadiansWithString() {
        this.evaluateAndValueCheck(
            "=radians(\"90\")",
            EXPRESSION_NUMBER_KIND.create(1.5707961)
        );
    }

    @Test
    public void testEvaluateRand() {
        this.evaluateAndValueCheck(
            "=rand() > 0",
            true
        );
    }

    @Test
    public void testEvaluateRandBetween() {
        this.evaluateAndValueCheck(
            "=randBetween(2, 34) >= 2",
            true
        );
    }

    @Test
    public void testEvaluateReadLine() {
        this.evaluateAndPrintedCheck(
            "=println(readLine())",
            new FakeTextReader() {
                @Override
                public Optional<String> readLine(final long timeout) {
                    return Optional.of("Hello World");
                }
            },
            "Hello World\n"
        );
    }

    private final static EmailAddress READ_STORAGE_TEXT_USER = EmailAddress.parse("storageReadText@example.com");

    private final static StoragePath READ_STORAGE_TEXT_JSON_PATH = StoragePath.parse("/parent123/file.json");

    private final static String READ_STORAGE_TEXT_JSON_TEXT = "{ \"hello\": \"world\" }";

    private final static StoragePath READ_STORAGE_TEXT_TXT_PATH = StoragePath.parse("/parent123/file.txt");

    private final static String READ_STORAGE_TEXT_FILE_CONTENT_TEXT = "FileContentText123\n" +
        "line2";

    @Test
    public void testEvaluateReadStorageWithJsonFile() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        this.evaluateAndPrintedCheck(
            "=readStorage(\"/parent123/file.json\")",
            storageEnvironmentContext,
            JsonNode.parse(READ_STORAGE_TEXT_JSON_TEXT), // expected value
            "" // printed
        );
    }

    @Test
    public void testEvaluateReadStorageTextWithJsonFile() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        this.evaluateAndPrintedCheck(
            "=readStorageText(\"/parent123/file.json\")",
            storageEnvironmentContext,
            "{\n" +
                "  \"hello\": \"world\"\n" +
                "}", // expected value
            "" // printed
        );
    }

    @Test
    public void testEvaluateReadStorageTextWithTxtFile() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        this.evaluateAndPrintedCheck(
            "=readStorageText(\"/parent123/file.txt\")",
            storageEnvironmentContext,
            READ_STORAGE_TEXT_FILE_CONTENT_TEXT, // expected value
            "" // printed
        );
    }

    @Test
    public void testEvaluateReadStorageTextAndEnvironmentValueCurrentWorkingDirectoryAndRelativePath() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        storageEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContext.CURRENT_WORKING_DIRECTORY,
            StoragePath.parse("/parent123")
        );

        this.evaluateAndPrintedCheck(
            "=readStorageText(\"file.json\")",
            storageEnvironmentContext,
            "{\n" +
                "  \"hello\": \"world\"\n" +
                "}", // expected value
            "" // printed
        );
    }
    
    @Test
    public void testEvaluateRemoveEnvAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<String> name = EnvironmentValueName.with(
            "Hello",
            String.class
        );
        final String value = "Goodbye!";

        storageEnvironmentContext.setEnvironmentValue(
            name,
            value
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(removeEnv(\"Hello\"))",
            storageEnvironmentContext,
            value
        );

        // value deleted should be missing now
        this.environmentValueAndCheck(
            after,
            name
        );
    }

    @Test
    public void testEvaluateReplace() {
        this.evaluateAndValueCheck(
            "=replace(\"XYZ123\",4,3,\"456\")",
            "XYZ456"
        );
    }

    @Test
    public void testEvaluateRept() {
        this.evaluateAndValueCheck(
            "=rept(\"abc\", 3)",
            "abcabcabc"
        );
    }

    @Test
    public void testEvaluateReptWithStringNumberLiteral() {
        this.evaluateAndValueCheck(
            "=rept(\"abc\", \"3\")",
            "abcabcabc"
        );
    }

    @Test
    public void testEvaluateRight() {
        this.evaluateAndValueCheck(
            "=right(\"abc\")",
            "c"
        );
    }

    @Test
    public void testEvaluateRight2() {
        this.evaluateAndValueCheck(
            "=right(\"abc\", 2)",
            "bc"
        );
    }

    @Test
    public void testEvaluateRomanWithNumber() {
        this.evaluateAndValueCheck(
            "=roman(123)",
            "CXXIII"
        );
    }

    @Test
    public void testEvaluateRomanWithStringNumberLiteral() {
        this.evaluateAndValueCheck(
            "=roman(\"123\")",
            "CXXIII"
        );
    }

    @Test
    public void testEvaluateRound() {
        this.evaluateAndValueCheck(
            "=round(5.7845, 1)",
            EXPRESSION_NUMBER_KIND.create(5.8)
        );
    }

    @Test
    public void testEvaluateRoundDown() {
        this.evaluateAndValueCheck(
            "=roundDown(1.25, 1)",
            EXPRESSION_NUMBER_KIND.create(1.2)
        );
    }

    @Test
    public void testEvaluateRoundUp() {
        this.evaluateAndValueCheck(
            "=roundUp(1.25, 1)",
            EXPRESSION_NUMBER_KIND.create(1.3)
        );
    }

    @Test
    public void testEvaluateRoundWithStringNumberLiteral() {
        this.evaluateAndValueCheck(
            "=round(\"5.7845\", \"1\")",
            EXPRESSION_NUMBER_KIND.create(5.8)
        );
    }

    @Test
    public void testEvaluateRow() {
        this.evaluateAndValueCheck(
            "=row(A99)",
            EXPRESSION_NUMBER_KIND.create(99)
        );
    }

    @Test
    public void testEvaluateRowsWithCell() {
        this.evaluateAndValueCheck(
            "=rows(Z99)",
            EXPRESSION_NUMBER_KIND.create(1)
        );
    }

    @Test
    public void testEvaluateRowsWithRange() {
        this.evaluateAndValueCheck(
            "=rows(B1:D1)",
            EXPRESSION_NUMBER_KIND.create(1)
        );
    }

    @Test
    public void testEvaluateRowsWithRange2() {
        this.evaluateAndValueCheck(
            "=rows(B3:D6)",
            EXPRESSION_NUMBER_KIND.create(4)
        );
    }

    @Test
    public void testEvaluateRunScript() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(STORAGE_RUN_SCRIPT_USER)
        );

        this.evaluateAndPrintedCheck(
            "=runScript(\"/test.script\")",
            storageEnvironmentContext,
            "ScriptResponse123", // expected value
            "" // printed
        );
    }

    private final static StoragePath RUN_SCRIPT_PATH = StoragePath.parse("/test.script");

    private final static String RUN_SCRIPT_FILE = "concat(\"Script\", \"Response123\")";

    private final static EmailAddress STORAGE_RUN_SCRIPT_USER = EmailAddress.parse("runScript@example.com");


    @Test
    public void testEvaluateSaveSpreadsheetMetadata() {
        final SpreadsheetMetadata expected = this.metadata()
            .set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                SPREADSHEET_ID
            ).set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_NAME,
                SPREADSHEET_NAME
            );

        final SpreadsheetEngineContext context = this.evaluateAndPrintedCheck(
            "=saveSpreadsheetMetadata(setSpreadsheetMetadataValue(loadSpreadsheetMetadata(\"123\"),\"spreadsheetName\",\"SpreadsheetName456\"))",
            expected, // expected value
            "" // expected printed
        );

        this.checkEquals(
            expected,
            context.loadMetadata(SPREADSHEET_ID)
                .orElse(null),
            "Unable to load saved SpreadsheetMetadata"
        );
    }

    @Test
    public void testEvaluateSearchCaseWithInsensitiveFound() {
        this.evaluateAndValueCheck(
            "=search(\"bc\", \"ABCDE\")",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateSearchCaseWithSensitiveFound() {
        this.evaluateAndValueCheck(
            "=search(\"bc\", \"abcde\")",
            EXPRESSION_NUMBER_KIND.create(2)
        );
    }

    @Test
    public void testEvaluateSearchCaseWithQuestionMark() {
        this.evaluateAndValueCheck(
            "=search(\"1?3\", \"before 123 after\")",
            EXPRESSION_NUMBER_KIND.create(1 + "before ".length())
        );
    }

    @Test
    public void testEvaluateSearchCaseWithQuestionMark2() {
        this.evaluateAndValueCheck(
            "=search(\"1?3\", \"before 111 123 after\")",
            EXPRESSION_NUMBER_KIND.create(1 + "before 111 ".length())
        );
    }

    @Test
    public void testEvaluateSearchCaseWithWildcard() {
        this.evaluateAndValueCheck(
            "=search(\"1*4\", \"before 1234 after\")",
            EXPRESSION_NUMBER_KIND.create(1 + "before ".length())
        );
    }

    @Test
    public void testEvaluateSearchNotFound() {
        this.evaluateAndValueCheck(
            "=search(\"!\", \"abcde\")",
            EXPRESSION_NUMBER_KIND.create(0)
        );
    }

    @Test
    public void testEvaluateSecond() {
        this.evaluateAndValueCheck(
            "=second(time(12, 58, 59))",
            EXPRESSION_NUMBER_KIND.create(59)
        );
    }

    @Test
    public void testEvaluateSetAlpha() {
        this.evaluateAndValueCheck(
            "=setAlpha(\"#112233\", \"64\")",
            Color.parseRgb("#112233")
                .set(
                    RgbColorComponent.alpha((byte) 64)
                )
        );
    }

    @Test
    public void testEvaluateSetBlue() {
        this.evaluateAndValueCheck(
            "=setBlue(\"#112233\", \"255\")",
            Color.parseRgb("#112233")
                .set(
                    RgbColorComponent.blue((byte) 255)
                )
        );
    }

    @Test
    public void testEvaluateSetCharset() {
        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=setCharset(\"US-ASCII\")",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            ""
        );

        this.charsetAndCheck(
            after,
            StandardCharsets.US_ASCII
        );
    }
    
    @Test
    public void testEvaluateSetCurrency() {
        final EnvironmentContext context = this.evaluateAndPrintedCheck(
            "=setCurrency(\"NZD\")",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            ""
        );

        this.currencyAndCheck(
            context,
            Currency.getInstance("NZD")
        );
    }
    
    @Test
    public void testEvaluateSetCurrentWorkingDirectory() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<StoragePath> name = StorageEnvironmentContext.CURRENT_WORKING_DIRECTORY;

        storageEnvironmentContext.removeEnvironmentValue(
            name
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=setCurrentWorkingDirectory(\"/dir1/dir2/dir3\")",
            storageEnvironmentContext,
            ""
        );

        this.environmentValueAndCheck(
            after,
            name,
            StoragePath.parse("/dir1/dir2/dir3")
        );
    }

    @Test
    public void testEvaluateSetEnvAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<String> name = EnvironmentValueName.with(
            "Hello",
            String.class
        );
        final String value = "Goodbye!";

        storageEnvironmentContext.setEnvironmentValue(
            name,
            value
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(setEnv(\"Hello\", \"Replacement2\"))",
            storageEnvironmentContext,
            value
        );

        this.environmentValueAndCheck(
            after,
            name,
            "Replacement2"
        );
    }

    @Test
    public void testEvaluateSetEnvWithSpreadsheetIdStringAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<SpreadsheetId> name = SpreadsheetEnvironmentContextFactory.SPREADSHEET_ID;

        storageEnvironmentContext.setEnvironmentValue(
            name,
            SPREADSHEET_ID
        );

        this.evaluateAndPrintedCheck(
            "=print(setEnv(\"spreadsheetId\", 123))",
            storageEnvironmentContext,
            "123"
        );

        this.environmentValueAndCheck(
            storageEnvironmentContext,
            name,
            SPREADSHEET_ID
        );
    }

    @Test
    public void testEvaluateSetGreen() {
        this.evaluateAndValueCheck(
            "=setGreen(\"#112233\", \"255\")",
            Color.parseRgb("#112233")
                .set(
                    RgbColorComponent.green((byte) 255)
                )
        );
    }

    @Test
    public void testEvaluateSetHomeDirectory() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<StoragePath> name = StorageEnvironmentContext.HOME_DIRECTORY;

        storageEnvironmentContext.removeEnvironmentValue(
            name
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=setHomeDirectory(\"/dir1/dir2/dir3\")",
            storageEnvironmentContext,
            ""
        );

        this.environmentValueAndCheck(
            after,
            name,
            StoragePath.parse("/dir1/dir2/dir3")
        );
    }
    
    @Test
    public void testEvaluateSetHostWithAbsoluteUrlAndString() {
        this.evaluateAndValueCheck(
            "=setHost(\"https://example.com/path1\", \"DIFFERENT.EXAMPLE.COM\")",
            Url.parseAbsolute("https://DIFFERENT.EXAMPLE.COM/path1")
        );
    }

    @Test
    public void testEvaluateSetHostWithEmailAddressAndString() {
        this.evaluateAndValueCheck(
            "=setHost(\"user@example.com\", \"DIFFERENT.EXAMPLE.COM\")",
            EmailAddress.parse("user@DIFFERENT.EXAMPLE.COM")
        );
    }

    @Test
    public void testEvaluateSetHostWithMailToUrlAndString() {
        this.evaluateAndValueCheck(
            "=setHost(\"mailto:user@example.com\", \"DIFFERENT.EXAMPLE.COM\")",
            Url.parseMailTo("mailto:user@DIFFERENT.EXAMPLE.COM")
        );
    }

    @Test
    public void testEvaluateSetIndentationAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<Indentation> name = EnvironmentValueName.INDENTATION;

        storageEnvironmentContext.setEnvironmentValue(
            name,
            Indentation.SPACES4
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(setIndentation(\"      \"))",
            storageEnvironmentContext,
            "null"
        );

        this.environmentValueAndCheck(
            after,
            name,
            Indentation.with("      ")
        );
    }
    
    @Test
    public void testEvaluateSetLineEndingAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<LineEnding> name = EnvironmentValueName.LINE_ENDING;

        storageEnvironmentContext.setEnvironmentValue(
            name,
            LineEnding.NL
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(setLineEnding(\"CR\"))",
            storageEnvironmentContext,
            "null"
        );

        this.environmentValueAndCheck(
            after,
            name,
            LineEnding.CR
        );
    }
    
    @Test
    public void testEvaluateSetLocaleAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<Locale> name = EnvironmentValueName.LOCALE;

        storageEnvironmentContext.setEnvironmentValue(
            name,
            Locale.ENGLISH
        );

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(setLocale(\"FR\"))",
            storageEnvironmentContext,
            "null"
        );

        this.environmentValueAndCheck(
            after,
            name,
            Locale.forLanguageTag("FR")
        );
    }

    @Test
    public void testEvaluateSetRed() {
        this.evaluateAndValueCheck(
            "=setRed(\"#123\", \"9\")",
            Color.parseRgb("#123")
                .set(
                    RgbColorComponent.red((byte) 9)
                )
        );
    }

    @Test
    public void testEvaluateSetSpreadsheetMetadataValue() {
        final SpreadsheetMetadata spreadsheetMetadata = this.metadata();

        final SpreadsheetEngineContext context = this.evaluateAndValueCheck(
            "=setSpreadsheetMetadataValue(\"spreadsheetName\", \"DifferentSpreadsheetName789\")",
            spreadsheetMetadata
                .set(
                    SpreadsheetMetadataPropertyName.SPREADSHEET_NAME,
                    DIFFERENT_SPREADSHEET_NAME
                )
        );

        // must load SpreadsheetMetadata because BasicSpreadsheetEngineContext#spreadsheetMetadata is not refreshed after spreadsheet save.
        final SpreadsheetId id = context.spreadsheetMetadataOrFail()
            .getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID);

        this.checkNotEquals(
            DIFFERENT_SPREADSHEET_NAME,
            context.storeRepository()
                .metadatas()
                .loadOrFail(id)
                .getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_NAME),
            "spreadsheetMetadata"
        );
    }

    @Test
    public void testEvaluateSetStyle() {
        this.evaluateAndValueCheck(
            "=setStyle(hyperlink(\"https://example.com\"),\"color: #123456\")",
            TextNode.hyperlink(
                Url.parseAbsolute("https://example.com")
            ).setTextStyle(
                TextStyle.EMPTY.set(
                    TextStylePropertyName.COLOR,
                    Color.parse("#123456")
                )
            )
        );
    }

    @Test
    public void testEvaluateSetTextWithHyperlink() {
        this.evaluateAndValueCheck(
            "=setText(hyperlink(\"https://example.com\"),\"Text123\")",
            TextNode.hyperlink(
                Url.parseAbsolute("https://example.com")
            ).setText("Text123")
        );
    }

    @Test
    public void testEvaluateSetTextWithStringAndString() {
        this.evaluateAndValueCheck(
            "=setText(\"LostText111\",\"Text222\")",
            TextNode.text(
                "LostText111"
            ).setText("Text222")
        );
    }

    @Test
    public void testEvaluateSetTimeOffsetAndPrint() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        final EnvironmentValueName<ZoneOffset> name = EnvironmentValueName.TIME_OFFSET;

        storageEnvironmentContext.setEnvironmentValue(
            name,
            ZoneOffset.ofHours(1)
        );

        System.out.println(ZoneOffset.ofHours(2));

        final EnvironmentContext after = this.evaluateAndPrintedCheck(
            "=print(setTimeOffset(\"+02:00\"))",
            storageEnvironmentContext,
            "null"
        );

        this.environmentValueAndCheck(
            after,
            name,
            ZoneOffset.ofHours(2)
        );
    }

    @Test
    public void testEvaluateSignWithNegativeNumber() {
        this.evaluateAndValueCheck(
            "=sign(-123)",
            EXPRESSION_NUMBER_KIND.create(-1)
        );
    }

    @Test
    public void testEvaluateSignWithZero() {
        this.evaluateAndValueCheck(
            "=sign(0)",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSignWithPositiveNumber() {
        this.evaluateAndValueCheck(
            "=sign(+123)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateSignWithPositiveNumberStringLiteral() {
        this.evaluateAndValueCheck(
            "=sign(\"+123\")",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateSinWithNumber() {
        this.evaluateAndValueCheck(
            "=sin(1)",
            EXPRESSION_NUMBER_KIND.create(0.841471)
        );
    }

    @Test
    public void testEvaluateSinWithString() {
        this.evaluateAndValueCheck(
            "=sin(\"1\")",
            EXPRESSION_NUMBER_KIND.create(0.841471)
        );
    }

    @Test
    public void testEvaluateSinhWithNumber() {
        this.evaluateAndValueCheck(
            "=sinh(1)",
            EXPRESSION_NUMBER_KIND.create(1.175201)
        );
    }

    @Test
    public void testEvaluateSinhWithString() {
        this.evaluateAndValueCheck(
            "=sinh(\"1\")",
            EXPRESSION_NUMBER_KIND.create(1.175201)
        );
    }

    @Test
    public void testEvaluateSpreadsheetUrl() {
        this.evaluateAndValueCheck(
            "=spreadsheetUrl()",
            Url.parseRelative("#/" + SPREADSHEET_ID.urlFragment())
        );
    }

    @Test
    public void testEvaluateSpreadsheetUrlWithString() {
        this.evaluateAndValueCheck(
            "=spreadsheetUrl(123456)",
            Url.parseRelative(
                "#/" +
                    SpreadsheetId.parse("123456")
                        .urlFragment()
            )
        );
    }

    @Test
    public void testEvaluateSqrtWithNegativeNumber() {
        this.evaluateAndValueCheck(
            "=sqrt(-1)",
            SpreadsheetErrorKind.VALUE.setMessage("Illegal sqrt(x) for x < 0: x = -1")
        );
    }

    @Test
    public void testEvaluateSqrtWithPositiveNumber() {
        this.evaluateAndValueCheck(
            "=sqrt(100)",
            EXPRESSION_NUMBER_KIND.create(10)
        );
    }

    @Test
    public void testEvaluateSqrtWithStringPositiveNumber() {
        this.evaluateAndValueCheck(
            "=sqrt(\"100\")",
            EXPRESSION_NUMBER_KIND.create(10)
        );
    }

    @Test
    public void testEvaluateStyle() {
        this.evaluateAndValueCheck(
            "=style(\"text-align: left;\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.TEXT_ALIGN,
                TextAlign.LEFT
            )
        );
    }

    @Test
    public void testEvaluateStyleGet() {
        this.evaluateAndValueCheck(
            "=styleGet(hyperlink(\"https://example.com\"), \"color\")",
            TextNode.hyperlink(
                    Url.parseAbsolute("https://example.com")
                ).textStyle()
                .get(TextStylePropertyName.COLOR)
                .orElse(null)
        );
    }

    @Test
    public void testEvaluateStyleGet2() {
        this.evaluateAndValueCheck(
            "=styleGet(styleSet(hyperlink(\"https://example.com\"),\"color\",\"#123456\"),\"color\")",
            TextNode.hyperlink(
                    Url.parseAbsolute("https://example.com")
                ).setTextStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.COLOR,
                        Color.parse("#123456")
                    )
                ).textStyle()
                .get(TextStylePropertyName.COLOR)
                .orElse(null)
        );
    }

    @Test
    public void testEvaluateStyleRemoveWithTextStyleAndString() {
        this.evaluateAndValueCheck(
            "=styleRemove(\"background-color: #111111; color: #222222\",\"color\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.parse("#111111")
            )
        );
    }

    @Test
    public void testEvaluateStyleRemoveWithTextNodeAndString() {
        this.evaluateAndValueCheck(
            "=styleRemove(styledText(\"HelloText\",\"background-color: #111111; color: #222222\"),\"color\")",
            TextNode.text("HelloText")
                .setTextStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.BACKGROUND_COLOR,
                        Color.parse("#111111")
                    )
                )
        );
    }

    @Test
    public void testEvaluateStyleRemoveIfWithTextStyleAndString() {
        this.evaluateAndValueCheck(
            "=styleRemoveIf(\"background-color: #111111; color: #222222\",\"color\", \"#222222\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.parse("#111111")
            )
        );
    }

    @Test
    public void testEvaluateStyleRemoveIfWithTextNodeAndString() {
        this.evaluateAndValueCheck(
            "=styleRemoveIf(styledText(\"HelloText\",\"background-color: #111111; color: #222222\"),\"color\",\"#222222\")",
            TextNode.text("HelloText")
                .setTextStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.BACKGROUND_COLOR,
                        Color.parse("#111111")
                    )
                )
        );
    }

    @Test
    public void testEvaluateStyleReplaceIfWithTextStyleAndString() {
        this.evaluateAndValueCheck(
            "=styleReplaceIf(\"background-color: #111111; color: #222222\",\"color\", \"#222222\",\"#333333\")",
            TextStyle.parse("background-color: #111111; color: #333333")
        );
    }

    @Test
    public void testEvaluateStyleReplaceIfWithTextNodeAndString() {
        this.evaluateAndValueCheck(
            "=styleReplaceIf(styledText(\"HelloText\",\"background-color: #111111; color: #222222\"),\"color\",\"#222222\",\"#333333\")",
            TextNode.text("HelloText")
                .setTextStyle(
                    TextStyle.parse("background-color: #111111; color: #333333")
                )
        );
    }

    @Test
    public void testEvaluateStyleSetWithStringAndStringAndString() {
        this.evaluateAndValueCheck(
            "=styleSet(\"background-color: #111111\",\"color\",\"#222222\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.parse("#111111")
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#222222")
            )
        );
    }

    @Test
    public void testEvaluateStyleSetWithTextStyleAndStringAndString() {
        this.evaluateAndValueCheck(
            "=styleSet(style(\"background-color: #111111\"),\"color\",\"#222222\")",
            TextStyle.EMPTY.set(
                TextStylePropertyName.BACKGROUND_COLOR,
                Color.parse("#111111")
            ).set(
                TextStylePropertyName.COLOR,
                Color.parse("#222222")
            )
        );
    }

    @Test
    public void testEvaluateStyleSetWithTextNodeAndStringAndString() {
        this.evaluateAndValueCheck(
            "=styleSet(styledText(\"HelloText123\",\"background-color: #111111\"),\"color\",\"#222222\")",
            TextNode.text("HelloText123")
                .setTextStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.BACKGROUND_COLOR,
                        Color.parse("#111111")
                    ).set(
                        TextStylePropertyName.COLOR,
                        Color.parse("#222222")
                    )
                )
        );
    }

    @Test
    public void testEvaluateStyleSetWithTextNodeAndStringAndString2() {
        this.evaluateAndValueCheck(
            "=styleSet(styledText(\"HelloText123\",style(\"background-color: #111111\")),\"color\",\"#222222\")",
            TextNode.text("HelloText123")
                .setTextStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.BACKGROUND_COLOR,
                        Color.parse("#111111")
                    ).set(
                        TextStylePropertyName.COLOR,
                        Color.parse("#222222")
                    )
                )
        );
    }

    @Test
    public void testEvaluateStyledText() {
        this.evaluateAndValueCheck(
            "=styledText(\"Text123\",\"color:#123456\")",
            TextNode.text("Text123")
                .setTextStyle(
                    TextStyle.parse("color:#123456")
                )
        );
    }

    @Test
    public void testEvaluateSubstitute() {
        this.evaluateAndValueCheck(
            "=substitute(\"123-456-7890\",\"-\",\"\") ",
            "1234567890"
        );
    }

    @Test
    public void testEvaluateSum() {
        this.evaluateAndValueCheck(
            "=sum(1,20,300,B1:D1)",
            Maps.of(
                "B1", "1000",
                "C1", "2000",
                "D1", "9999"
            ),
            EXPRESSION_NUMBER_KIND.create(13320)
        );
    }

    @Test
    public void testEvaluateSumMissingCell() {
        this.evaluateAndValueCheck(
            "=sum(B2)",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSumMissingCell2() {
        this.evaluateAndValueCheck(
            "=sum(123+B2)",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateSumMissingCellRange() {
        this.evaluateAndValueCheck(
            "=sum(B2:B3)",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSumMissingCellRange2() {
        this.evaluateAndValueCheck(
            "=sum(B2:B3,123)",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateSumMissingCellRange3() {
        this.evaluateAndValueCheck(
            "=sum(123,B2:B3)",
            Maps.of(
                "B2", "1000"
            ),
            EXPRESSION_NUMBER_KIND.create(123 + 1000)
        );
    }

    @Test
    public void testEvaluateSumIfOne() {
        this.evaluateAndValueCheck(
            "=sumIf(123, 123)",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateSumIfZero() {
        this.evaluateAndValueCheck(
            "=sumIf(123, 456)",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSumIfSomeValuesFiltered() {
        this.evaluateAndValueCheck(
            "=sumIf(A2:A4, \">100\")",
            Maps.of(
                "A2", "=1", //
                "A3", "=200", //
                "A4", "=\"400\"" // string with number converted
            ),
            EXPRESSION_NUMBER_KIND.create(600)
        );
    }

    @Test
    public void testEvaluateSumIfsScalarMatched() {
        this.evaluateAndValueCheck(
            "=sumIfs(123, \"apple\", \"apple\")",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateSumIfsScalarNotMatched() {
        this.evaluateAndValueCheck(
            "=sumIfs(123, \"apple\", \"orange\")",
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSumIfsSingleCriteria() {
        this.evaluateAndValueCheck(
            "=sumIfs(B2:B5, A2:A5, \"apple\")",
            Map.ofEntries(
                Map.entry("A2", "=\"Apple\""),
                Map.entry("B2", "=10"),
                Map.entry("A3", "=\"orange\""),
                Map.entry("B3", "=20"),
                Map.entry("A4", "=\"apple\""),
                Map.entry("B4", "=30"),
                Map.entry("A5", "=\"pear\""),
                Map.entry("B5", "=40")
            ),
            EXPRESSION_NUMBER_KIND.create(40)
        );
    }

    @Test
    public void testEvaluateSumIfsMultipleCriteria() {
        this.evaluateAndValueCheck(
            "=sumIfs(C2:C6, A2:A6, \"a*\", B2:B6, \">10\")",
            Map.ofEntries(
                Map.entry("A2", "=\"apple\""),
                Map.entry("B2", "=5"),
                Map.entry("C2", "=100"),
                Map.entry("A3", "=\"apricot\""),
                Map.entry("B3", "=15"),
                Map.entry("C3", "=200"),
                Map.entry("A4", "=\"banana\""),
                Map.entry("B4", "=25"),
                Map.entry("C4", "=300"),
                Map.entry("A5", "=\"Avocado\""),
                Map.entry("B5", "=30"),
                Map.entry("C5", "=400"),
                Map.entry("A6", "=\"apple\""),
                Map.entry("B6", "=10"),
                Map.entry("C6", "=500")
            ),
            EXPRESSION_NUMBER_KIND.create(600)
        );
    }

    @Test
    public void testEvaluateSumIfsCriteriaFromCellReferences() {
        this.evaluateAndValueCheck(
            "=sumIfs(C2:C5, A2:A5, D2, B2:B5, E2)",
            Map.ofEntries(
                Map.entry("A2", "=\"east\""),
                Map.entry("B2", "=100"),
                Map.entry("C2", "=10"),
                Map.entry("A3", "=\"west\""),
                Map.entry("B3", "=200"),
                Map.entry("C3", "=20"),
                Map.entry("A4", "=\"east\""),
                Map.entry("B4", "=250"),
                Map.entry("C4", "=30"),
                Map.entry("A5", "=\"east\""),
                Map.entry("B5", "=50"),
                Map.entry("C5", "=40"),
                Map.entry("D2", "=\"east\""),
                Map.entry("E2", "=\">=100\"")
            ),
            EXPRESSION_NUMBER_KIND.create(40)
        );
    }

    @Test
    public void testEvaluateSumIfsTwoDimensionalRanges() {
        this.evaluateAndValueCheck(
            "=sumIfs(A2:B3, C2:D3, \">5\")",
            Map.ofEntries(
                Map.entry("A2", "=1"),
                Map.entry("B2", "=20"),
                Map.entry("A3", "=300"),
                Map.entry("B3", "=4000"),
                Map.entry("C2", "=1"),
                Map.entry("D2", "=10"),
                Map.entry("C3", "=6"),
                Map.entry("D3", "=2")
            ),
            EXPRESSION_NUMBER_KIND.create(320)
        );
    }

    @Test
    public void testEvaluateSumIfsIgnoresNonNumericAndBlankInSumRange() {
        this.evaluateAndValueCheck(
            "=sumIfs(B2:B6, A2:A6, \"yes\")",
            Map.ofEntries(
                Map.entry("A2", "=\"yes\""),
                Map.entry("B2", "=10"),
                Map.entry("A3", "=\"yes\""),
                Map.entry("B3", "=\"text\""),
                Map.entry("A4", "=\"yes\""),
                Map.entry("A5", "=\"yes\""),
                Map.entry("B5", "=true()"),
                Map.entry("A6", "=\"yes\""),
                Map.entry("B6", "=25")
            ),
            EXPRESSION_NUMBER_KIND.create(35)
        );
    }

    @Test
    public void testEvaluateSumIfsNoMatchReturnsZero() {
        this.evaluateAndValueCheck(
            "=sumIfs(B2:B4, A2:A4, \"none\")",
            Maps.of(
                "A2", "=\"a\"",
                "B2", "=10",
                "A3", "=\"b\"",
                "B3", "=20",
                "A4", "=\"c\"",
                "B4", "=30"
            ),
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testEvaluateSumIfsRangeLengthMismatchFails() {
        this.evaluateAndValueCheck(
            "=sumIfs(A2:A4, B2:B3, 1)",
            SpreadsheetErrorKind.VALUE.setMessage("Criteria range 1 length 2 != 3")
        );
    }

    @Test
    public void testEvaluateSumIfsRangeShapeMismatchFails() {
        this.evaluateAndValueCheck(
            "=sumIfs(A2:B4, C2:E3, \">0\")",
            SpreadsheetErrorKind.VALUE.setMessage("Criteria range 1 shape 3x2 != 2x3")
        );
    }

    @Test
    public void testEvaluateSumIfsMissingCriteriaFails() {
        this.evaluateAndValueCheck(
            "=sumIfs(A2:A4, B2:B4, 1, C2:C4)",
            SpreadsheetErrorKind.VALUE.setMessage("sumIfs: Missing parameter(s): criteria-2")
        );
    }

    @Test
    public void testEvaluateSumIfsErrorInUnmatchedRowIgnored() {
        this.evaluateAndValueCheck(
            "=sumIfs(B2:B4, A2:A4, \"ok\")",
            Maps.of(
                "A2", "=\"ok\"",
                "B2", "=10",
                "A3", "=\"skip\"",
                "B3", "=1/0",
                "A4", "=\"ok\"",
                "B4", "=30"
            ),
            EXPRESSION_NUMBER_KIND.create(40)
        );
    }

    @Test
    public void testEvaluateSumIfsErrorInMatchedRowPropagated() {
        this.evaluateAndValueCheck(
            "=sumIfs(B2:B4, A2:A4, \"ok\")",
            Maps.of(
                "A2", "=\"ok\"",
                "B2", "=10",
                "A3", "=\"ok\"",
                "B3", "=1/0",
                "A4", "=\"skip\"",
                "B4", "=30"
            ),
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
        );
    }

    @Test
    public void testEvaluateSwitchFirst() {
        this.evaluateAndValueCheck(
            "=switch(1, 1, \"One\", 2, \"Two\", 3, 333)",
            "One"
        );
    }

    @Test
    public void testEvaluateSwitchFirstString() {
        this.evaluateAndValueCheck(
            "=switch(\"1\", \"1\", \"One\", 2, \"Two\", 3, 333)",
            "One"
        );
    }

    @Test
    public void testEvaluateSwitchSecond() {
        this.evaluateAndValueCheck(
            "=switch(\"TWO22\", 1, \"One\", \"Two22\", \"Two\", 3, 333, \"switch-default\")",
            "Two"
        );
    }

    @Test
    public void testEvaluateSwitchDefaults() {
        this.evaluateAndValueCheck(
            "=switch(999, 1, \"One\", 22, \"Two\", 3, 333, \"switch-default\")",
            "switch-default"
        );
    }

    @Test
    public void testEvaluateTanWithNumber() {
        this.evaluateAndValueCheck(
            "=tan(2)",
            EXPRESSION_NUMBER_KIND.create(-2.18504)
        );
    }

    @Test
    public void testEvaluateTanWithString() {
        this.evaluateAndValueCheck(
            "=tan(\"2\")",
            EXPRESSION_NUMBER_KIND.create(-2.18504)
        );
    }

    @Test
    public void testEvaluateTanhWithNumber() {
        this.evaluateAndValueCheck(
            "=tanh(2)",
            EXPRESSION_NUMBER_KIND.create(0.9640276)
        );
    }

    @Test
    public void testEvaluateTanhWithString() {
        this.evaluateAndValueCheck(
            "=tanh(\"2\")",
            EXPRESSION_NUMBER_KIND.create(0.9640276)
        );
    }

    @Test
    public void testEvaluateTemplateWithPlainTextString() {
        this.evaluateAndValueCheck(
            "=template(\"Hello World 123\")",
            "Hello World 123"
        );
    }

    @Test
    public void testEvaluateTemplateWithNamedParameter() {
        this.evaluateAndValueCheck(
            "=template(\"Hello ${hello} !!!\", \"hello\", \"WORLD\")",
            "Hello WORLD !!!"
        );
    }

    @Test
    public void testEvaluateTemplateWithNamedParameter2() {
        this.evaluateAndValueCheck(
            "=template(\"Hello ${hello1} and ${hello2} !!!\", \"hello1\", \"WORLD\", \"hello2\", \"WORLD2\")",
            "Hello WORLD and WORLD2 !!!"
        );
    }

    @Test
    public void testEvaluateTemplateWithExpression() {
        this.evaluateAndValueCheck(
            "=template(\"Before ${sum(1,2,3)} After\")",
            "Before 6 After"
        );
    }

    @Test
    public void testEvaluateTemplateWithUnknownLabel() {
        this.evaluateAndValueCheck(
            "=template(\"${Hello} 123\")",
            "#NAME? 123"
        );
    }

    @Test
    public void testEvaluateTemplateWithLabel() {
        final SpreadsheetMetadata metadata = this.metadata()
            .set(
                SpreadsheetMetadataPropertyName.TEXT_FORMATTER,
                SpreadsheetPattern.DEFAULT_TEXT_FORMAT_PATTERN.spreadsheetFormatterSelector()
            );

        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();
        final SpreadsheetMetadata saved = metadataStore.save(metadata);

        final SpreadsheetStoreRepository repo = SpreadsheetStoreRepositories.treeMap(metadataStore);

        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        spreadsheetEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            saved.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            SpreadsheetContexts.fixedSpreadsheetId(
                MEDIA_TYPE_DETECTOR,
                SPREADSHEET_METADATA_CREATOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                repo,
                HATEOS_ROUTER_FACTORY,
                CURRENCY_LOCALE_CONTEXT,
                spreadsheetEnvironmentContext,
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    SpreadsheetConvertersConverterProviders.spreadsheetConverters(
                        (ProviderContext p) -> metadata.dateTimeConverter(
                            SPREADSHEET_FORMATTER_PROVIDER,
                            SPREADSHEET_PARSER_PROVIDER,
                            p
                        )
                    ),
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FORM_HANDLER_PROVIDER,
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                ),
                PROVIDER_CONTEXT
            ),
            TERMINAL_CONTEXT
        );

        final SpreadsheetCellReference labelTarget = SpreadsheetSelection.parseCell("B2");

        SPREADSHEET_ENGINE.saveLabel(
            SpreadsheetSelection.labelName("Hello")
                .setLabelMappingReference(labelTarget),
            context
        );

        SPREADSHEET_ENGINE.saveCell(
            labelTarget.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of("WORLD")
                )
            ),
            context
        );

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=template(\"${Hello} 123\")")
        );

        final SpreadsheetCell savedCell = SPREADSHEET_ENGINE.saveCell(
                cell,
                context
            ).cell(cell.reference())
            .get();

        this.checkEquals(
            TextNode.text("WORLD 123"),
            savedCell.output()
                .orElse(null)
        );
    }

    @Test
    public void testEvaluateTextWithDate() {
        this.evaluateAndValueCheck(
            "=text(date(1999,12,31), \"yyyy mm dd\")",
            "1999 12 31"
        );
    }

    @Test
    public void testEvaluateTextWithDateTime() {
        this.evaluateAndValueCheck(
            "=text(now(), \"yyyy mm dd hh mm ss\")",
            "1999 12 31 12 58 59"
        );
    }

    @Test
    public void testEvaluateTextWithNumber() {
        this.evaluateAndValueCheck(
            "=text(123.5, \"$0000.0000$\")",
            "$0123.5000$"
        );
    }

    @Test
    public void testEvaluateTextWithString() {
        this.evaluateAndValueCheck(
            "=text(\"abc\", \"Ignored-pattern\")",
            "abc"
        );
    }

    @Test
    public void testEvaluateTextWithTime() {
        this.evaluateAndValueCheck(
            "=text(time(12,58,59), \"ss hh mm\")",
            "59 12 58"
        );
    }

    @Test
    public void testEvaluateTextJoin() {
        this.evaluateAndFormattedCheck(
            "=textJoin(\",\", true(), \"a\", \"b\", \"\", \"d\")",
            TextNode.text("a,b,da,b,d")
        );
    }

    @Test
    public void testEvaluateTextMatchWithStringLiteral() {
        this.evaluateAndValueCheck(
            "=textMatch(\"*e*\", \"Hello\")",
            true
        );
    }

    @Test
    public void testEvaluateTime() {
        this.evaluateAndValueCheck(
            "=time(12, 58, 59)",
            LocalTime.of(12, 58, 59)
        );
    }

    @Test
    public void testEvaluateTWithText() {
        this.evaluateAndValueCheck(
            "=t(\"abc123\")",
            "abc123"
        );
    }

    @Test
    public void testEvaluateToday() {
        this.evaluateAndValueCheck(
            "=today()",
            HAS_NOW.now()
                .toLocalDate()
        );
    }

    @Test
    public void testEvaluateToGrayWithColor() {
        this.evaluateAndValueCheck(
            "=toGray(color(\"#123\"))",
            Color.parse("#123")
                .toRgb()
                .toGray()
        );
    }

    @Test
    public void testEvaluateToGrayWithStringRgb() {
        this.evaluateAndValueCheck(
            "=toGray(\"#123\")",
            Color.parse("#123")
                .toRgb()
                .toGray()
        );
    }

    @Test
    public void testEvaluateToHslColorWithColor() {
        this.evaluateAndValueCheck(
            "=toHslColor(color(\"#123456\"))",
            Color.parse("#123456")
                .toHsl()
        );
    }

    @Test
    public void testEvaluateToHslColorWithString() {
        this.evaluateAndValueCheck(
            "=toHslColor(\"#123456\")",
            Color.parse("#123456")
                .toHsl()
        );
    }

    @Test
    public void testEvaluateToHsvColorWithColor() {
        this.evaluateAndValueCheck(
            "=toHsvColor(color(\"#123456\"))",
            Color.parse("#123456")
                .toHsv()
        );
    }

    @Test
    public void testEvaluateToHsvColorWithString() {
        this.evaluateAndValueCheck(
            "=toHsvColor(\"#123456\")",
            Color.parse("#123456")
                .toHsv()
        );
    }
    
    @Test
    public void testEvaluateToRgbColorWithColor() {
        this.evaluateAndValueCheck(
            "=toRgbColor(color(\"#123456\"))",
            Color.parse("#123456")
                .toRgb()
        );
    }

    @Test
    public void testEvaluateToRgbColorWithString() {
        this.evaluateAndValueCheck(
            "=toRgbColor(\"#123456\")",
            Color.parse("#123456")
                .toRgb()
        );
    }
    
    @Test
    public void testEvaluateToRgbHexStringWithColor() {
        this.evaluateAndValueCheck(
            "=toRgbHexString(color(\"#123456\"))",
            Color.parse("#123456")
                .toRgb()
                .toHexString()
        );
    }

    @Test
    public void testEvaluateToRgbHexStringWithString() {
        this.evaluateAndValueCheck(
            "=toRgbHexString(\"#123456\")",
            Color.parse("#123456")
                .toRgb()
                .toHexString()
        );
    }

    @Test
    public void testEvaluateToWebColorNameWithColor() {
        this.evaluateAndValueCheck(
            "=toWebColorName(color(\"blue\"))",
            WebColorName.BLUE
        );
    }

    @Test
    public void testEvaluateToWebColorNameWithString() {
        this.evaluateAndValueCheck(
            "=toWebColorName(\"blue\")",
            WebColorName.BLUE
        );
    }

    @Test
    public void testEvaluateTreeTextWithJsonNode() {
        this.evaluateAndValueCheck(
            "=treeText(json(\"{\"\"hello\"\": \"\"world\"\"}\"))",
            "{\n" +
                "  \"hello\": \"world\"\n" +
                "}\n"
        );
    }

    @Test
    public void testEvaluateTreeTextWithString() {
        this.evaluateAndValueCheck(
            "=treeText(\"a b c\")",
            "a b c"
        );
    }

    @Test
    public void testEvaluateTrim() {
        this.evaluateAndValueCheck(
            "=trim(\"  a  b  c  \")",
            "a b c"
        );
    }

    @Test
    public void testEvaluateTrue() {
        this.evaluateAndValueCheck(
            "=true()",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateTrue2() {
        this.evaluateAndValueCheck(
            "=true()",
            Maps.of("A2", "=true()"),
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateTrunc() {
        this.evaluateAndValueCheck(
            "=trunc(999.999,1)",
            EXPRESSION_NUMBER_KIND.create(999.9)
        );
    }

    @Test
    public void testEvaluateTruncWithNegativePlaces() {
        this.evaluateAndValueCheck(
            "=trunc(999.999,-2)",
            EXPRESSION_NUMBER_KIND.create(900)
        );
    }

    @Test
    public void testEvaluateTruncWithNegativePlacesStrings() {
        this.evaluateAndValueCheck(
            "=trunc(\"999.999\",\"-2\")",
            EXPRESSION_NUMBER_KIND.create(900)
        );
    }

    @Test
    public void testEvaluateTypeWithNumber() {
        this.evaluateAndValueCheck(
            "=type(123)",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateTypeWithDate() {
        this.evaluateAndValueCheck(
            "=type(date(2000, 1, 1))",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateTypeWithErrorDivByZero() {
        this.evaluateAndValueCheck(
            "=type(1/0)",
            EXPRESSION_NUMBER_KIND.create(16)
        );
    }

    @Test
    public void testEvaluateUnichar97() {
        this.evaluateAndValueCheck(
            "=unichar(97)",
            'a'
        );
    }

    @Test
    public void testEvaluateUnichar1000() {
        this.evaluateAndValueCheck(
            "=unichar(1000)",
            Character.valueOf((char) 1000)
        );
    }

    @Test
    public void testEvaluateUnicodeA() {
        this.evaluateAndValueCheck(
            "=unicode(\"A\")",
            EXPRESSION_NUMBER_KIND.create((int) 'A')
        );
    }

    @Test
    public void testEvaluateUnicodeChar1000() {
        final char c = 1000;
        this.evaluateAndValueCheck(
            "=unicode(\"" + c + "\")",
            EXPRESSION_NUMBER_KIND.create((int) c)
        );
    }

    private final static StoragePath MOUNT_POINT = StoragePath.parse("/mount1/");

    @Test
    public void testEvaluateUnmountStorage() {
        final SpreadsheetEngineContext context = this.evaluateAndPrintedCheck(
            "=unmountStorage(\"/mount1/\")",
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            null, // expected value
            "" // printed
        );

        this.storageMountPointsAndCheck(
            context,
            StorageMountPoint.with(
                StoragePath.ROOT,
                SpreadsheetStorages.treeMapStore()
            )
        );
    }

    @Test
    public void testEvaluateUpperWithNumber() {
        this.evaluateAndValueCheck(
            "=upper(1.25)",
            this.metadataWithStrangeNumberFormatPattern(),
            "1.25"
        );
    }

    @Test
    public void testEvaluateUpperWithString() {
        this.evaluateAndValueCheck(
            "=upper(\"ABCxyz\")",
            this.metadataWithStrangeNumberFormatPattern(),
            "ABCXYZ"
        );
    }

    @Test
    public void testEvaluateUrlWithStringAbsoluteUrl() {
        this.evaluateAndValueCheck(
            "=url(\"https://example.com/path1\")",
            Url.parseAbsolute("https://example.com/path1")
        );
    }

    @Test
    public void testEvaluateUrlWithStringDataUrl() {
        this.evaluateAndValueCheck(
            "=url(\"data:,Hello%2C%20World%21\")",
            Url.parseData("data:,Hello%2C%20World%21")
        );
    }

    @Test
    public void testEvaluateUrlWithStringRelativeUrl() {
        this.evaluateAndValueCheck(
            "=url(\"/path1?k1=v1#fragment111\")",
            Url.parseRelative("/path1?k1=v1#fragment111")
        );
    }

    @Test
    public void testEvaluateValueWithNumber() {
        this.evaluateAndValueCheck(
            "=value(123)",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateValueTypeWithString() {
        this.evaluateAndValueCheck(
            "=valueType(\"Currency\")",
            ValueType.CURRENCY
        );
    }

    @Test
    public void testEvaluateValidationChoiceListWithListOfString() {
        // SpreadsheetCell#SpreadsheetFormula will wrap any Collection with a SpreadsheetError#VALUE
        this.evaluateAndValueCheck(
            "=ValidationChoiceList(list(\"Label1\"))",
            SpreadsheetErrorKind.VALUE.spreadsheetError()
                .setValue(
                    Optional.of(
                        ValidationChoiceList.EMPTY.concat(
                            ValidationChoice.with(
                                "Label1",
                                Optional.of("Label1")
                            )
                        )
                    )
                )
        );
    }

    @Test
    public void testEvaluateValidationChoiceListWithCsvStringFails() {
        // SpreadsheetCell#SpreadsheetFormula will wrap any Collection with a SpreadsheetError#VALUE
        this.evaluateAndValueCheck(
            "=ValidationChoiceList(\"Label1,Label2,Label3\")",
            SpreadsheetErrorKind.VALUE.spreadsheetError()
                .setValue(
                    Optional.of(
                        "validationChoiceList: values: Cannot convert \"Label1,Label2,Label3\" to List"
                    )
                )
        );
    }

    @Test
    public void testEvaluateValidationError() {
        this.evaluateAndValueCheck(
            "=ValidationError(\"#N/A Hello message 123\")",
            SpreadsheetForms.error(SpreadsheetSelection.A1)
                .setMessage("Hello message 123")
        );
    }

    // Converting String  "#N/A Hello message 456" will fail because the Context#validationReference will be absent
    // because MODE=FORMULA and not MODE=VALIDATION
    @Test
    public void testEvaluateValidationErrorIfTrueAndString() {
        this.evaluateAndValueCheck(
            "=ValidationErrorIf(true(), \"#N/A Hello message 456\")",
            SpreadsheetErrorKind.VALUE.setMessage("validationErrorIf: validationError: Cannot convert \"#N/A Hello message 456\" to ValidationError")
        );
    }

    @Test
    public void testEvaluateValidationErrorIfTrueAndValidationError() {
        this.evaluateAndValueCheck(
            "=ValidationErrorIf(true(), ValidationError(\"#N/A Hello message 123\"))",
            SpreadsheetForms.error(SpreadsheetSelection.A1)
                .setMessage("Hello message 123")
        );
    }

    @Test
    public void testEvaluateValidationValue() {
        this.evaluateAndValueCheck(
            "=ValidationValue()",
            SpreadsheetError.selectionNotFound(
                SpreadsheetSelection.labelName("value")
            )
        );
    }

    @Test
    public void testEvaluateValueWithString() {
        this.evaluateAndValueCheck(
            "=value(\"123\")",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testEvaluateValueWithInvalidString() {
        this.evaluateAndValueCheck(
            "=value(\"abc\")",
            SpreadsheetErrorKind.VALUE.setMessage("value: number: Cannot convert \"abc\" to ExpressionNumber")
        );
    }

    @Test
    public void testEvaluateWeekday() {
        this.evaluateAndValueCheck(
            "=weekday(date(2022, 5, 12))",
            EXPRESSION_NUMBER_KIND.create(5)
        );
    }

    @Test
    public void testEvaluateWeeknum() {
        this.evaluateAndValueCheck(
            "=weeknum(date(2000, 2, 1))",
            EXPRESSION_NUMBER_KIND.create(6)
        );
    }

    @Test
    public void testEvaluateWriteStorage() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        final SpreadsheetExpressionEvaluationContext context = this.evaluateAndPrintedCheck(
            "=writeStorage(\"/created.txt\",\"Hello\")",
            storageEnvironmentContext,
            null, // expected value
            "" // printed
        ).spreadsheetExpressionEvaluationContext(
            SpreadsheetExpressionEvaluationContext.NO_SPREADSHEET_CELL,
            SpreadsheetExpressionReferenceLoaders.empty()
        );

        this.checkEquals(
            "Hello",
            context.loadStorage(
                StoragePath.parse("/created.txt")
            ).flatMap(
                StorageValue::value
            ).orElse(null)
        );
    }

    @Test
    public void testEvaluateWriteStorageText() {
        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        storageEnvironmentContext.setUser(
            Optional.of(READ_STORAGE_TEXT_USER)
        );

        final SpreadsheetExpressionEvaluationContext context = this.evaluateAndPrintedCheck(
            "=writeStorageText(\"/created.txt\",\"Hello\")",
            storageEnvironmentContext,
            null, // expected value
            "" // printed
        ).spreadsheetExpressionEvaluationContext(
            SpreadsheetExpressionEvaluationContext.NO_SPREADSHEET_CELL,
            SpreadsheetExpressionReferenceLoaders.empty()
        );

        this.checkEquals(
            "Hello",
            context.loadStorage(
                StoragePath.parse("/created.txt")
            ).flatMap(
                StorageValue::value
            ).orElse(null)
        );
    }

    @Test
    public void testEvaluateYear() {
        this.evaluateAndValueCheck(
            "=year(date(1999, 12, 31))",
            EXPRESSION_NUMBER_KIND.create(1999)
        );
    }

    @Test
    public void testEvaluateXorTrueTrueTrue() {
        this.evaluateAndValueCheck(
            "=xor(true(), true(), true())",
            Boolean.TRUE
        );
    }

    @Test
    public void testEvaluateXorFalseFalseTrue() {
        this.evaluateAndValueCheck(
            "=xor(true(), false(), true())",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateXorFalseFalseFalseFalse() {
        this.evaluateAndValueCheck(
            "=xor(false(), false(), false(), false())",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateXorFalseFalseFalseFalseStringLiterals() {
        this.evaluateAndValueCheck(
            "=xor(\"false\", \"false\", \"false\", \"false\")",
            Boolean.FALSE
        );
    }

    @Test
    public void testEvaluateXorTrueFalseStringLiterals() {
        this.evaluateAndValueCheck(
            "=xor(\"true\", \"false\")",
            Boolean.TRUE
        );
    }

    // evaluateAndCheckValue............................................................................................

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            (Object) null, // NO EXPECTED VALUE
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final Object expectedValue,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            expectedValue,
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final TextReader terminalInput,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            terminalInput,
            null, // NO EXPECTED VALUE
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final TextReader terminalInput,
                                                             final Object expectedValue,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            terminalInput,
            STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment(),
            HasSpreadsheetCell.NO_SPREADSHEET_CELL,
            expectedValue,
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final StorageEnvironmentContext storageEnvironmentContext,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            storageEnvironmentContext,
            (Object) null, // no expected value
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final StorageEnvironmentContext storageEnvironmentContext,
                                                             final Object expectedValue,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            null, // input
            storageEnvironmentContext,
            HasSpreadsheetCell.NO_SPREADSHEET_CELL,
            expectedValue,
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final StorageEnvironmentContext storageEnvironmentContext,
                                                             final SpreadsheetCell spreadsheetCell,
                                                             final Object expectedValue,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            null, // input
            storageEnvironmentContext,
            Optional.of(spreadsheetCell),
            expectedValue,
            expectedOutput
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final TextReader terminalInput,
                                                             final StorageEnvironmentContext storageEnvironmentContext,
                                                             final Optional<SpreadsheetCell> spreadsheetCell,
                                                             final Object expectedValue,
                                                             final String expectedOutput) {
        return this.evaluateAndPrintedCheck(
            formula,
            terminalInput,
            storageEnvironmentContext,
            spreadsheetCell,
            expectedValue,
            expectedOutput,
            null // expectedError
        );
    }

    private SpreadsheetEngineContext evaluateAndPrintedCheck(final String formula,
                                                             final TextReader terminalInput,
                                                             final StorageEnvironmentContext storageEnvironmentContext,
                                                             final Optional<SpreadsheetCell> spreadsheetCell,
                                                             final Object expectedValue,
                                                             final String expectedOutput,
                                                             final String expectedError) {
        final SpreadsheetMetadata metadata = this.metadata();

        final SpreadsheetMetadata spreadsheetMetadata = metadata.set(
            SpreadsheetMetadataPropertyName.SCRIPTING_FUNCTIONS,
            metadata.getOrFail(SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS)
        );

        final StringBuilder output = new StringBuilder();
        final StringBuilder error = new StringBuilder();

        StorageEnvironmentContext storageEnvironmentContext2 = StorageEnvironmentContexts.basic(
            storageEnvironmentContext
                .environment()
                .setCanLog(
                    TerminalCanLogs.terminalContext(
                        new FakeTerminalContext() {

                            @Override
                            public void logEnter(final LoggerPath logger) {
                                // nop
                            }

                            @Override
                            public void logExit() {
                                // nop
                            }

                            @Override
                            public Printer output() {
                                return this.outputPrinter;
                            }

                            private final Printer outputPrinter = Printers.stringBuilder(
                                output,
                                storageEnvironmentContext
                            );

                            @Override
                            public Printer error() {
                                return this.errorPrinter;
                            }

                            private final Printer errorPrinter = Printers.stringBuilder(
                                error,
                                storageEnvironmentContext
                            );
                        }
                    )
                ).environmentContext()
                .cloneEnvironment()
        );

        final TerminalContext terminalContext = TerminalContexts.basic(
            TerminalId.with(1),
            () -> true,
            null != terminalInput ?
                terminalInput :
                TextReaders.fake(),
            null != output ?
                Printers.stringBuilder(
                    output,
                    LineEnding.NL
                ) :
                Printers.fake(),
            null != error ?
                Printers.stringBuilder(
                    error,
                    LineEnding.NL
                ) :
                Printers.fake(),
            (e, c) -> {
                throw new UnsupportedOperationException();
            },
            (Object exitValue) -> {
                throw new UnsupportedOperationException();
            },
            storageEnvironmentContext2
        );
        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();

        final SpreadsheetMetadata saved = metadataStore.save(spreadsheetMetadata);

        final Map<SpreadsheetId, SpreadsheetStoreRepository> spreadsheetIdToSpreadsheetStoreRepository = Maps.sorted();

        final Storage<SpreadsheetStorageContext> storage = SpreadsheetStorages.mount(
            SpreadsheetStorages.treeMapStore()
        );

        spreadsheetIdToSpreadsheetStoreRepository.put(
            saved.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID),
            SpreadsheetStoreRepositories.treeMap(metadataStore)
        );

        final SpreadsheetMetadata otherMetadata = metadataStore.save(
            spreadsheetMetadata.set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                SPREADSHEET_ID
            )
        );
        spreadsheetIdToSpreadsheetStoreRepository.put(
            otherMetadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID),
            SpreadsheetStoreRepositories.treeMap(metadataStore)
        );

        storageEnvironmentContext2.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SERVER_URL,
            SERVER_URL
        );
        storageEnvironmentContext2.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            saved.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
        );

        final SpreadsheetEngineContext spreadsheetEngineContext = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.SCRIPTING,
            SpreadsheetContexts.mutableSpreadsheetId(
                MEDIA_TYPE_DETECTOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                (SpreadsheetId id) -> {
                    final SpreadsheetStoreRepository repo = spreadsheetIdToSpreadsheetStoreRepository.get(id);
                    if (null == repo) {
                        throw new IllegalArgumentException("Unknown spreadsheet id: " + id);
                    }
                    return Optional.of(
                        new FakeSpreadsheetContext() {
                            @Override
                            public SpreadsheetStoreRepository storeRepository() {
                                return repo;
                            }
                        }
                    );
                },
                SpreadsheetMetadataContexts.basic(
                    SPREADSHEET_METADATA_CREATOR,
                    metadataStore
                ),
                CURRENCY_LOCALE_CONTEXT,
                SpreadsheetEnvironmentContexts.basic(
                    SPREADSHEET_METADATA_LOADER,
                    storage,
                    storageEnvironmentContext2
                ),
                this.spreadsheetProvider(spreadsheetMetadata),
                ProviderContexts.fake()
            ),
            terminalContext
        );

        // testEvaluateUnmountStorage will unmount
        storage.mount(
            StorageMountPoint.with(
                MOUNT_POINT,
                SpreadsheetStorages.treeMapStore()
            ),
            spreadsheetEngineContext
        );

        // only SCRIPTING allows updatable EnvironmentContext
        final SpreadsheetExpressionEvaluationContext spreadsheetExpressionEvaluationContext = spreadsheetEngineContext.setSpreadsheetMetadataMode(SpreadsheetMetadataMode.SCRIPTING)
            .spreadsheetExpressionEvaluationContext(
                spreadsheetCell,
                SpreadsheetExpressionReferenceLoaders.spreadsheetStoreRepository(
                    spreadsheetEngineContext.storeRepository()
                )
            );

        if (Optional.of(READ_STORAGE_TEXT_USER).equals(spreadsheetExpressionEvaluationContext.user())) {
            spreadsheetExpressionEvaluationContext.saveStorage(
                StorageValue.with(READ_STORAGE_TEXT_JSON_PATH)
                    .setValue(
                        Optional.of(
                            JsonNode.parse(READ_STORAGE_TEXT_JSON_TEXT)
                        )
                    )
            );
            spreadsheetExpressionEvaluationContext.saveStorage(
                StorageValue.with(READ_STORAGE_TEXT_TXT_PATH)
                    .setValue(
                        Optional.of(READ_STORAGE_TEXT_FILE_CONTENT_TEXT)
                    )
            );
        }

        if (Optional.of(STORAGE_LIST_USER).equals(spreadsheetExpressionEvaluationContext.user())) {
            STORAGE_VALUE_INFO_LIST.forEach(
                i ->
                    spreadsheetExpressionEvaluationContext.saveStorage(
                        StorageValue.with(
                            i.path()
                        ).setValue(
                            Optional.of(1)
                        )
                    )
            );
        }

        if (Optional.of(STORAGE_RUN_SCRIPT_USER).equals(spreadsheetExpressionEvaluationContext.user())) {
            spreadsheetExpressionEvaluationContext.saveStorage(
                StorageValue.with(RUN_SCRIPT_PATH)
                    .setValue(
                        Optional.of(RUN_SCRIPT_FILE)
                    )
            );
        }

        final Object value = spreadsheetExpressionEvaluationContext.evaluateExpression(
            spreadsheetEngineContext.parseFormula(
                    TextCursors.charSequence(formula),
                    SpreadsheetExpressionEvaluationContext.NO_SPREADSHEET_CELL
                ).toExpression(spreadsheetExpressionEvaluationContext)
                .orElseThrow(() -> new IllegalStateException("Unable to make Expression"))
        );

        if (null != expectedValue) {
            this.checkEquals(
                expectedValue,
                value,
                () -> "Evaluated " + CharSequences.quoteAndEscape(formula) + " returned value"
            );
        }

        if (null != expectedOutput) {
            this.checkEquals(
                expectedOutput,
                output.toString(),
                () -> "Evaluated " + CharSequences.quoteAndEscape(formula) + " printed output"
            );
        }

        if (null != expectedError) {
            this.checkEquals(
                expectedError,
                error.toString(),
                () -> "Evaluated " + CharSequences.quoteAndEscape(formula) + " printed error"
            );
        }

        return spreadsheetEngineContext;
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final String formula,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ),
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final SpreadsheetCell save,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            save,
            Maps.empty(),
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final String formula,
                                                           final SpreadsheetMetadata metadata,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ),
            metadata,
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final SpreadsheetCell save,
                                                           final SpreadsheetMetadata metadata,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            save,
            Maps.empty(),
            metadata,
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final String formula,
                                                           final Map<String, String> preload,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ),
            preload,
            this.metadata(),
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final SpreadsheetCell save,
                                                           final Map<String, String> preload,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            save,
            preload,
            this.metadata(),
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final String formula,
                                                           final Map<String, String> preload,
                                                           final SpreadsheetMetadata metadata,
                                                           final Object expectedValue) {
        return this.evaluateAndValueCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ),
            preload,
            metadata,
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndValueCheck(final SpreadsheetCell save,
                                                           final Map<String, String> preload,
                                                           final SpreadsheetMetadata metadata,
                                                           final Object expectedValue) {
        return this.evaluateAndCheck(
            save,
            preload,
            metadata,
            Optional.ofNullable(expectedValue),
            null // not checking formatted
        );
    }

    private void evaluateAndFormattedCheck(final String formula,
                                           final TextNode expectedValue) {
        this.evaluateAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ),
            Maps.empty(),
            expectedValue
        );
    }

    private SpreadsheetEngineContext evaluateAndFormattedCheck(final SpreadsheetCell save,
                                                               final Map<String, String> preload,
                                                               final TextNode expectedFormatted) {
        return this.evaluateAndCheck(
            save,
            preload,
            null, // no value
            Optional.ofNullable(expectedFormatted)
        );
    }

    private SpreadsheetEngineContext evaluateAndCheck(final SpreadsheetCell save,
                                                      final Map<String, String> preload,
                                                      final Optional<?> expectedValue,
                                                      final Optional<TextNode> formatted) {
        return this.evaluateAndCheck(
            save,
            preload,
            this.metadata(),
            expectedValue,
            formatted
        );
    }

    // FORMULA_CONVERTER added "form-and-validation" allowing some validation functions to be better tested.
    private SpreadsheetMetadata metadata() {
        final ConverterSelector scriptingConverter = HasSpreadsheetMetadataTesting.SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.SCRIPTING_CONVERTER);

        return SpreadsheetMetadata.EMPTY
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_NAME, SPREADSHEET_NAME)
            .set(SpreadsheetMetadataPropertyName.LOCALE, LOCALE)
            .loadFromLocale(
                CURRENCY_CONTEXT.setLocaleContext(
                    LocaleContexts.jre(LOCALE)
                )
            )
            .set(
                SpreadsheetMetadataPropertyName.AUDIT_INFO,
                AUDIT_INFO
            ).set(SpreadsheetMetadataPropertyName.CELL_CHARACTER_WIDTH, 1)
            .set(SpreadsheetMetadataPropertyName.DATE_OFFSET, Converters.EXCEL_1904_DATE_SYSTEM_OFFSET)
            .set(
                SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT,
                DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT
            ).set(SpreadsheetMetadataPropertyName.DEFAULT_YEAR, 20)
            .set(
                SpreadsheetMetadataPropertyName.ERROR_FORMATTER,
                SpreadsheetFormatterSelector.parse("badge-error default-text")
            ).set(SpreadsheetMetadataPropertyName.EXPRESSION_NUMBER_KIND, EXPRESSION_NUMBER_KIND)
            .set(
                SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
                scriptingConverter
            ).set(
                SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS,
                EXPRESSION_FUNCTION_PROVIDER.expressionFunctionInfos()
                    .aliasSet()
            ).set(
                SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER,
                ConverterSelector.parse("collection(null-to-number, simple, text, number, date-time, value, boolean, error-throwing, color, expression, environment, locale, plugins, properties, spreadsheet-metadata, style, text-node, template, net, optional-to, collection-to)")
            ).set(SpreadsheetMetadataPropertyName.PRECISION, MathContext.DECIMAL32.getPrecision())
            .set(SpreadsheetMetadataPropertyName.ROUNDING_MODE, RoundingMode.HALF_UP)
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern("#.###").spreadsheetFormatterSelector())
            .set(
                SpreadsheetMetadataPropertyName.SCRIPTING_CONVERTER,
                scriptingConverter
            ).set(
                SpreadsheetMetadataPropertyName.SCRIPTING_FUNCTIONS,
                EXPRESSION_FUNCTION_PROVIDER.expressionFunctionInfos()
                    .aliasSet() // spreadsheetMetadataSet
            ).set(SpreadsheetMetadataPropertyName.TEXT_FORMATTER, SpreadsheetPattern.parseTextFormatPattern("@@").spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TWO_DIGIT_YEAR, 20)
            .set(
                SpreadsheetMetadataPropertyName.STYLE,
                TextStyle.EMPTY.set(TextStylePropertyName.WIDTH, Length.pixel(50.0))
                    .set(TextStylePropertyName.HEIGHT, Length.pixel(50.0))
            ).set(
                SpreadsheetMetadataPropertyName.COMPARATORS,
                SpreadsheetComparatorAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.CONVERTERS,
                SpreadsheetConvertersConverterProviders.ALL.aliasSet()
            ).set(
                SpreadsheetMetadataPropertyName.EXPORTERS,
                SpreadsheetExporterAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.FORM_HANDLERS,
                FormHandlerAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.FORMATTERS,
                SpreadsheetFormatterAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.FUNCTIONS,
                SpreadsheetExpressionFunctionProviders.ALL.aliasSet()
            ).set(
                SpreadsheetMetadataPropertyName.IMPORTERS,
                SpreadsheetImporterAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.PARSERS,
                SpreadsheetParserAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATORS,
                ValidatorAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
                ConverterSelector.parse("simple")
            );
    }

    private SpreadsheetMetadata metadataWithStrangeNumberFormatPattern() {
        return this.metadata()
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern("\"Number:\"#.###").spreadsheetFormatterSelector());
    }

    private SpreadsheetEngineContext evaluateAndCheck(final SpreadsheetCell save,
                                                      final Map<String, String> preload,
                                                      final SpreadsheetMetadata metadata,
                                                      final Optional<?> expectedValue,
                                                      final Optional<TextNode> formatted) {
        return this.evaluateAndCheck(
            save,
            preload,
            metadata,
            expectedValue,
            formatted,
            TerminalContexts.fake()
        );
    }

    private SpreadsheetEngineContext evaluateAndCheck(final SpreadsheetCell save,
                                                      final Map<String, String> preload,
                                                      final SpreadsheetMetadata metadata,
                                                      final Optional<?> expectedValue,
                                                      final Optional<TextNode> formatted,
                                                      final TerminalContext terminalContext) {
        final SpreadsheetEngine engine = SpreadsheetEngines.basic();

        final SpreadsheetMetadataMode mode = save.formula()
            .text()
            .contains("spreadsheetMetadataSet") ? // HACK: testEvaluateSpreadsheetMetadataSet if FORMULA spreadsheetMetadataSet will fail because environment is readonly
            SpreadsheetMetadataMode.SCRIPTING :
            SpreadsheetMetadataMode.FORMULA;
        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();
        final SpreadsheetMetadata saved1 = metadataStore.save(metadata);

        // #testEvaluateGetSpreadsheetMetadataValueWithSpreadsheetIdAndPropertyName
        metadataStore.save(
            metadata.remove(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID
            ).set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_NAME,
                DIFFERENT_SPREADSHEET_NAME
            )
        );

        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();
        SpreadsheetEnvironmentContext.SERVER_URL.setEnvironmentValue(
            SERVER_URL,
            storageEnvironmentContext
        );
        SpreadsheetEnvironmentContext.SPREADSHEET_ID.setEnvironmentValue(
            saved1.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID),
            storageEnvironmentContext
        );

        // HACK: testEvaluateSpreadsheetMetadataSet if FORMULA spreadsheetMetadataSet will fail because environment is readonly
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            mode,
            SpreadsheetContexts.fixedSpreadsheetId(
                MEDIA_TYPE_DETECTOR,
                SPREADSHEET_METADATA_CREATOR,
                MULTIPLIER,
                SPREADSHEET_ENGINE,
                SpreadsheetStoreRepositories.treeMap(metadataStore),
                HATEOS_ROUTER_FACTORY,
                CURRENCY_LOCALE_CONTEXT,
                SpreadsheetEnvironmentContexts.basic(
                    SPREADSHEET_METADATA_LOADER,
                    SpreadsheetStorages.mount(
                        SpreadsheetStorages.treeMapStore()
                    ),
                    storageEnvironmentContext
                ),
                this.spreadsheetProvider(metadata),
                PROVIDER_CONTEXT
            ),
            terminalContext
        );

        // save all the preload cells, these will contain references in the test cell.
        for (final Map.Entry<String, String> referenceToExpression : preload.entrySet()) {
            final String reference = referenceToExpression.getKey();
            final String formula = referenceToExpression.getValue();

            engine.saveCell(
                SpreadsheetSelection.parseCell(reference)
                    .setFormula(SpreadsheetFormula.EMPTY.setText(formula)),
                context
            );
        }

        final SpreadsheetCellReference cellReference = save.reference();
        final SpreadsheetFormula cellFormula = save.formula();

        final SpreadsheetCell saved = engine.saveCell(
                save,
                context
            ).cell(cellReference)
            .orElseThrow(() -> new AssertionError("Missing " + cellReference + " after saving " + cellFormula));

        if (null != formatted) {
            this.checkEquals(
                formatted,
                saved.output(),
                cellReference + "=" + cellFormula + "\n" +
                    preload.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue())
                        .collect(Collectors.joining("\n"))
            );
        }

        if (null != expectedValue) {
            this.checkEquals(
                expectedValue,
                saved.formula()
                    .errorOrValue(),
                cellReference + "=" + cellFormula + "\n" +
                    preload.entrySet().stream()
                        .map(e -> e.getKey() + "=" + e.getValue())
                        .collect(Collectors.joining("\n"))
            );
        }

        return context;
    }

    private SpreadsheetProvider spreadsheetProvider(final SpreadsheetMetadata spreadsheetMetadata) {
        return SpreadsheetProviders.basic(
            SPREADSHEET_COMPARATOR_PROVIDER,
            SpreadsheetConvertersConverterProviders.spreadsheetConverters(
                (ProviderContext p) -> spreadsheetMetadata.dateTimeConverter(
                    SPREADSHEET_FORMATTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    p
                )
            ),
            CURRENCY_EXCHANGE_RATER_PROVIDER,
            SPREADSHEET_EXPORTER_PROVIDER,
            EXPRESSION_FUNCTION_PROVIDER,
            SPREADSHEET_FORMATTER_PROVIDER,
            FORM_HANDLER_PROVIDER,
            SPREADSHEET_IMPORTER_PROVIDER,
            SPREADSHEET_PARSER_PROVIDER,
            VALIDATOR_PROVIDER
        );
    }

    // isPure..........................................................................................................

    // HAS_NOW()
    // TODAY()
    // RAND()
    // RANDBETWEEN()
    // OFFSET()
    // INDIRECT()
    // CELL() // depends on arguments
    // INFO() // depends on arguments
    @Test
    public void testIsPure() {
        final SpreadsheetExpressionEvaluationContext context = SpreadsheetExpressionEvaluationContexts.fake();

        final List<ExpressionFunction<?, SpreadsheetExpressionEvaluationContext>> pureFunctions = Lists.array();
        final ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> provider = SpreadsheetExpressionFunctionProviders.expressionFunctionProvider(walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY);

        provider.expressionFunctionInfos()
            .forEach(
                i -> {
                    final boolean pure;

                    final ExpressionFunctionName name = i.name();

                    switch (name.value().toLowerCase()) {
                        case "cell":
                        case "debug":
                        case "deletestorage":
                        case "exit":
                        case "filestorage":
                        case "getcharset":
                        case "getcurrency":
                        case "getcurrentworkingdirectory":
                        case "getenv":
                        case "gethomedirectory":
                        case "getindentation":
                        case "getlineending":
                        case "getlocale":
                        case "gettimeoffset":
                        case "getuser":
                        case "getvalidator":
                        case "info":
                        case "liststorage":
                        case "logginglevel":
                        case "logerror":
                        case "loginfo":
                        case "logmessage":
                        case "logwarn":
                        case "memorystorage":
                        case "mountstorage":
                        case "mountpoints":
                        case "now":
                        case "offset":
                        case "print":
                        case "printenv":
                        case "println":
                        case "rand":
                        case "randbetween":
                        case "readline":
                        case "readstorage":
                        case "readstoragetext":
                        case "removeenv":
                        case "runscript":
                        case "setcharset":
                        case "setcurrentworkingdirectory":
                        case "setenv":
                        case "sethomedirectory":
                        case "setcurrency":
                        case "setindentation":
                        case "setlineending":
                        case "setlocale":
                        case "settimeoffset":
                        case "setuser":
                        case "shell":
                        case "today":
                        case "unmountstorage":
                        case "validationerrorif":
                        case "validationvalue":
                        case "writestorage":
                        case "writestoragetext":
                            pure = false;
                            break;
                        default:
                            pure = true;
                            break;
                    }

                    final ExpressionFunction<?, SpreadsheetExpressionEvaluationContext> function = provider.expressionFunction(
                        name,
                        Lists.empty(),
                        PROVIDER_CONTEXT
                    );
                    if (function.isPure(context) != pure) {
                        pureFunctions.add(function);
                    }
                });

        this.checkEquals(
            Lists.empty(),
            pureFunctions,
            () -> "functions"
        );
    }

    // README...........................................................................................................

    // not really a test, basically a tool to help update the function list present in the README.
    @Test
    public void testReadmePrintFunctionList() {
        final Set<ExpressionFunctionInfo> functions = SpreadsheetExpressionFunctionProviders.expressionFunctionProvider(walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY)
            .expressionFunctionInfos();

        System.out.println(functions.size());

        functions.forEach(
            i ->
                System.out.println("  - " + i.name())
        );
    }

    // PublicStaticHelperTesting........................................................................................

    @Test
    public void testPublicStaticMethodsWithoutMathContextParameter() {
        this.publicStaticMethodParametersTypeCheck(MathContext.class);
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetExpressionFunctions> type() {
        return SpreadsheetExpressionFunctions.class;
    }

    @Override
    public boolean canHavePublicTypes(final Method method) {
        return false;
    }
}
