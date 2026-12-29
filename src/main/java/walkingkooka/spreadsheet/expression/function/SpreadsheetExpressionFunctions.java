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

import javaemul.internal.annotations.GwtIncompatible;
import walkingkooka.Cast;
import walkingkooka.color.AlphaRgbColorComponent;
import walkingkooka.color.BlueRgbColorComponent;
import walkingkooka.color.Color;
import walkingkooka.color.GreenRgbColorComponent;
import walkingkooka.color.HslColor;
import walkingkooka.color.HsvColor;
import walkingkooka.color.RedRgbColorComponent;
import walkingkooka.color.RgbColor;
import walkingkooka.color.WebColorName;
import walkingkooka.color.expression.function.ColorExpressionFunctions;
import walkingkooka.currency.CurrencyCode;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.environment.expression.function.EnvironmentExpressionFunctions;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.net.HasHostAddress;
import walkingkooka.net.HostAddress;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.expression.function.NetExpressionFunctions;
import walkingkooka.reflect.PublicStaticHelper;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.validation.SpreadsheetValidationReference;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.storage.Storage;
import walkingkooka.storage.StorageMountPoint;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValueInfoList;
import walkingkooka.storage.expression.function.StorageExpressionFunctions;
import walkingkooka.terminal.expression.function.TerminalExpressionFunctions;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.MultiLineText;
import walkingkooka.tree.expression.ExpressionFunctionName;
import walkingkooka.tree.expression.ExpressionNumber;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.ExpressionFunctions;
import walkingkooka.tree.expression.function.booleann.BooleanExpressionFunctions;
import walkingkooka.tree.expression.function.datetime.DateTimeExpressionFunctions;
import walkingkooka.tree.expression.function.engineering.EngineeringExpressionFunctions;
import walkingkooka.tree.expression.function.number.NumberExpressionFunctions;
import walkingkooka.tree.expression.function.number.trigonometry.NumberTrigonometryExpressionFunctions;
import walkingkooka.tree.expression.function.stat.StatExpressionFunctions;
import walkingkooka.tree.expression.function.string.StringExpressionFunctions;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.expression.function.JsonNodeExpressionFunctions;
import walkingkooka.tree.json.pointer.JsonPointer;
import walkingkooka.tree.json.select.JsonSelector;
import walkingkooka.tree.text.Badge;
import walkingkooka.tree.text.Border;
import walkingkooka.tree.text.Flag;
import walkingkooka.tree.text.Hyperlink;
import walkingkooka.tree.text.Image;
import walkingkooka.tree.text.Margin;
import walkingkooka.tree.text.Padding;
import walkingkooka.tree.text.Styleable;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.expression.function.TreeTextExpressionFunctions;
import walkingkooka.validation.ValidationChoiceList;
import walkingkooka.validation.ValidationError;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.expression.function.ValidatorExpressionFunctions;
import walkingkooka.validation.provider.ValidatorSelector;

import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Collection of static factory methods for numerous {@link ExpressionFunction}.
 */
public final class SpreadsheetExpressionFunctions implements PublicStaticHelper {

    /**
     * Constant that holds the OR function which is used to combine multiple query tests.
     */
    public final static ExpressionFunctionName OR = cellFindWizardHelperFunction(
        or()
    );

    /**
     * Constant that holds the textMatch function to be used by the find wizard when building the BIG query from cell component contains text boxes.
     */
    public final static ExpressionFunctionName TEXT_MATCH = cellFindWizardHelperFunction(
        textMatch()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#currency()} within a find.
     */
    public final static ExpressionFunctionName CELL_CURRENCY = cellFindWizardHelperFunction(
        cellCurrency()
    );
    
    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#dateTimeSymbols()} within a find.
     */
    public final static ExpressionFunctionName CELL_DATE_TIME_SYMBOLS = cellFindWizardHelperFunction(
        cellDateTimeSymbols()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#decimalNumberSymbols()}  within a find.
     */
    public final static ExpressionFunctionName CELL_DECIMAL_NUMBER_SYMBOLS = cellFindWizardHelperFunction(
        cellDecimalNumberSymbols()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#formatter()} within a find.
     */
    public final static ExpressionFunctionName CELL_FORMATTER = cellFindWizardHelperFunction(
        cellFormatter()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#formula()} within a find.
     */
    public final static ExpressionFunctionName CELL_FORMULA = cellFindWizardHelperFunction(
        cellFormula()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#locale()} ()} within a find.
     */
    public final static ExpressionFunctionName CELL_LOCALE = cellFindWizardHelperFunction(
        cellLocale()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#output()} within a find.
     */
    public final static ExpressionFunctionName CELL_OUTPUT = cellFindWizardHelperFunction(
        cellOutput()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#parser()} within a find.
     */
    public final static ExpressionFunctionName CELL_PARSER = cellFindWizardHelperFunction(
        cellParser()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#style()} within a find.
     */
    public final static ExpressionFunctionName CELL_STYLE = cellFindWizardHelperFunction(
        cellStyle()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetFormula#value()} within a find.
     */
    public final static ExpressionFunctionName CELL_VALUE = cellFindWizardHelperFunction(
        cellValue()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetFormula#valueType()} within a find.
     */
    public final static ExpressionFunctionName CELL_VALUE_TYPE = cellFindWizardHelperFunction(
        cellValueType()
    );

    /**
     * The function name of the getter that retrieve the {@link SpreadsheetCell#output()} within a find.
     */
    public final static ExpressionFunctionName CELL_VALIDATOR = cellFindWizardHelperFunction(
        cellValidator()
    );

    private static ExpressionFunctionName cellFindWizardHelperFunction(final ExpressionFunction<?, ?> function) {
        final ExpressionFunctionName name = function.name()
            .orElseThrow(() -> new IllegalStateException("Missing function for " + function));
        return name.setCaseSensitivity(
            walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY
        );
    }

    /**
     * {@see NumberExpressionFunctions#abs}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> abs() {
        return fixName(
            NumberExpressionFunctions.abs()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#acos}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> acos() {
        return fixName(
            NumberTrigonometryExpressionFunctions.acos()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctions#address}
     */
    public static ExpressionFunction<SpreadsheetCellReference, SpreadsheetExpressionEvaluationContext> address() {
        return SpreadsheetExpressionFunctionAddress.INSTANCE;
    }

    /**
     * {@see BooleanExpressionFunctions#and}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> and() {
        return fixName(
            BooleanExpressionFunctions.and()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#asin}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> asin() {
        return fixName(
            NumberTrigonometryExpressionFunctions.asin()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#atan}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> atan() {
        return fixName(
            NumberTrigonometryExpressionFunctions.atan()
        );
    }

    /**
     * {@see StatExpressionFunctions#average}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> average() {
        return fixName(
            StatExpressionFunctions.average()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctions#averageIf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> averageIf() {
        return SpreadsheetExpressionFunctionNumberIf.averageIf();
    }

    /**
     * {@see TreeTextExpressionFunctions.badge}
     */
    public static ExpressionFunction<Badge, SpreadsheetExpressionEvaluationContext> badge() {
        return fixName(
            TreeTextExpressionFunctions.badge()
        );
    }

    /**
     * {@see NumberExpressionFunctions#base}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> base() {
        return fixName(
            NumberExpressionFunctions.base()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#bin2dec}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> bin2dec() {
        return fixName(
            EngineeringExpressionFunctions.bin2dec()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#bin2hex}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> bin2hex() {
        return fixName(
            EngineeringExpressionFunctions.bin2hex()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#bin2oct}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> bin2oct() {
        return fixName(
            EngineeringExpressionFunctions.bin2oct()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#bitAnd}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> bitAnd() {
        return BITAND;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> BITAND = fixName(
        EngineeringExpressionFunctions.bitAnd()
    );

    /**
     * {@see EngineeringExpressionFunctions#bitOr}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> bitOr() {
        return BITOR;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> BITOR = fixName(
        EngineeringExpressionFunctions.bitOr()
    );

    /**
     * {@see EngineeringExpressionFunctions#bitXor}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> bitXor() {
        return BitXor;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> BitXor = fixName(
        EngineeringExpressionFunctions.bitXor()
    );

    /**
     * {@see TreeTextExpressionFunctions#border}
     */
    public static ExpressionFunction<Border, SpreadsheetExpressionEvaluationContext> border() {
        return fixName(
            TreeTextExpressionFunctions.border()
        );
    }
    
    /**
     * {@see NumberExpressionFunctions#ceil}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> ceil() {
        return fixName(
            NumberExpressionFunctions.ceil()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctions#cell}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> cell() {
        return SpreadsheetExpressionFunctionObjectCell.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellCurrency}
     */
    public static ExpressionFunction<Currency, SpreadsheetExpressionEvaluationContext> cellCurrency() {
        return SpreadsheetExpressionFunctionCellCurrency.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellDateTimeSymbols}
     */
    public static ExpressionFunction<DateTimeSymbols, SpreadsheetExpressionEvaluationContext> cellDateTimeSymbols() {
        return SpreadsheetExpressionFunctionCellDateTimeSymbols.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellDecimalNumberSymbols}
     */
    public static ExpressionFunction<DecimalNumberSymbols, SpreadsheetExpressionEvaluationContext> cellDecimalNumberSymbols() {
        return SpreadsheetExpressionFunctionCellDecimalNumberSymbols.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellFormatter}
     */
    public static ExpressionFunction<SpreadsheetFormatterSelector, SpreadsheetExpressionEvaluationContext> cellFormatter() {
        return SpreadsheetExpressionFunctionCellFormatter.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellLocale}
     */
    public static ExpressionFunction<Locale, SpreadsheetExpressionEvaluationContext> cellLocale() {
        return SpreadsheetExpressionFunctionCellLocale.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellFormula}
     */
    public static ExpressionFunction<SpreadsheetFormula, SpreadsheetExpressionEvaluationContext> cellFormula() {
        return SpreadsheetExpressionFunctionCellFormula.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellOutput}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> cellOutput() {
        return SpreadsheetExpressionFunctionCellOutput.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellParser}
     */
    public static ExpressionFunction<SpreadsheetParserSelector, SpreadsheetExpressionEvaluationContext> cellParser() {
        return SpreadsheetExpressionFunctionCellParser.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionCellStyle}
     */
    public static ExpressionFunction<TextStyle, SpreadsheetExpressionEvaluationContext> cellStyle() {
        return SpreadsheetExpressionFunctionCellStyle.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionObjectCellValidator}
     */
    public static ExpressionFunction<ValidatorSelector, SpreadsheetExpressionEvaluationContext> cellValidator() {
        return SpreadsheetExpressionFunctionCellValidator.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionObjectCellValue}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> cellValue() {
        return SpreadsheetExpressionFunctionCellValue.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionObjectCellValueType}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> cellValueType() {
        return SpreadsheetExpressionFunctionCellValueType.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#ascii}
     */
    public static ExpressionFunction<Character, SpreadsheetExpressionEvaluationContext> charFunction() {
        return CHAR_FUNCTION;
    }

    private final static ExpressionFunction<Character, SpreadsheetExpressionEvaluationContext> CHAR_FUNCTION = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>ascii()
        .setName(functionName("char"));

    /**
     * {@see BooleanExpressionFunctions#choose}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> choose() {
        return fixName(
            BooleanExpressionFunctions.choose()
        );
    }

    /**
     * {@see StringExpressionFunctions#clean}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> clean() {
        return fixName(
            StringExpressionFunctions.clean()
        );
    }

    /**
     * {@see StringExpressionFunctions#unicode}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> code() {
        return CODE;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> CODE = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>unicode()
        .setName(functionName("code"));

    /**
     * {@see ColorExpressionFunctions.#color}
     */
    public static ExpressionFunction<Color, SpreadsheetExpressionEvaluationContext> color() {
        return fixName(
            ColorExpressionFunctions.color()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberColumnOrRow#COLUMN}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> column() {
        return SpreadsheetExpressionFunctionNumberColumnOrRow.COLUMN;
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberColumnsOrRows#COLUMNS}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> columns() {
        return SpreadsheetExpressionFunctionNumberColumnsOrRows.COLUMNS;
    }

    /**
     * {@see StringExpressionFunctions#concat}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> concat() {
        return CONCAT;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> CONCAT = fixName(
        StringExpressionFunctions.concat()
    ).filterParameterValues(SpreadsheetExpressionFunctions::filterNonNullAndNotMissingCell);

    /**
     * {@see NumberTrigonometryExpressionFunctions#cos}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> cos() {
        return fixName(
            NumberTrigonometryExpressionFunctions.cos()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#cosh}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> cosh() {
        return fixName(
            NumberTrigonometryExpressionFunctions.cosh()
        );
    }

    /**
     * Counts the {@link ExpressionNumber} present in the parameter values
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> count() {
        return COUNT;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> COUNT = fixName(
        StatExpressionFunctions.<SpreadsheetExpressionEvaluationContext>count()
            .filterParameterValues(SpreadsheetExpressionFunctions::filterNumbers)
    );

    private static boolean filterNumbers(final Object value,
                                         final SpreadsheetExpressionEvaluationContext context) {
        return value instanceof ExpressionNumber |
            value instanceof LocalDate |
            value instanceof LocalDateTime |
            value instanceof LocalTime;
    }

    /**
     * Counts the values present in the parameter values, skipping missing or null values.
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> countA() {
        return COUNTA;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> COUNTA = StatExpressionFunctions.<SpreadsheetExpressionEvaluationContext>count()
        .filterParameterValues(SpreadsheetExpressionFunctions::filterNonNullAndNotMissingCell)
        .setName(functionName("countA"));

    /**
     * Counts the missing values or cells or null values
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> countBlank() {
        return SpreadsheetExpressionFunctionNumberCountBlank.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataCreate}
     */
    public static ExpressionFunction<SpreadsheetMetadata, SpreadsheetExpressionEvaluationContext> createSpreadsheetMetadata() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataCreate.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberIf#countIf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> countIf() {
        return SpreadsheetExpressionFunctionNumberIf.countIf();
    }

    /**
     * {@see ExpressionFunctions#currency}
     */
    public static ExpressionFunction<Currency, SpreadsheetExpressionEvaluationContext> currency() {
        return fixName(
            ExpressionFunctions.currency()
        );
    }
    
    /**
     * {@see ExpressionFunctions#currencyCode}
     */
    public static ExpressionFunction<CurrencyCode, SpreadsheetExpressionEvaluationContext> currencyCode() {
        return fixName(
            ExpressionFunctions.currencyCode()
        );
    }

    /**
     * {@see ExpressionFunctions#currencyValue}
     */
    public static ExpressionFunction<CurrencyValue, SpreadsheetExpressionEvaluationContext> currencyValue() {
        return fixName(
            ExpressionFunctions.currencyValue()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#date}
     */
    public static ExpressionFunction<LocalDate, SpreadsheetExpressionEvaluationContext> date() {
        return fixName(
            DateTimeExpressionFunctions.date()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#day}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> day() {
        return fixName(
            DateTimeExpressionFunctions.day()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#days}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> days() {
        return fixName(
            DateTimeExpressionFunctions.days()
        );
    }

    /**
     * {@see ExpressionFunctions#debug}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> debug() {
        return fixName(
            ExpressionFunctions.debug()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#dec2bin}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> dec2bin() {
        return fixName(
            EngineeringExpressionFunctions.dec2bin()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#dec2hex}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> dec2hex() {
        return fixName(
            EngineeringExpressionFunctions.dec2hex()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#dec2oct}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> dec2oct() {
        return fixName(
            EngineeringExpressionFunctions.dec2oct()
        );
    }

    /**
     * {@see NumberExpressionFunctions#decimal}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> decimal() {
        return fixName(
            NumberExpressionFunctions.decimal()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#degrees}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> degrees() {
        return fixName(
            NumberTrigonometryExpressionFunctions.degrees()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageDelete}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> deleteSpreadsheetMetadata() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataDelete.INSTANCE;
    }

    /**
     * {@see StorageExpressionFunctions#storageDelete}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> deleteStorage() {
        return fixName(
            StorageExpressionFunctions.deleteStorage()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#delta}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> delta() {
        return fixName(
            EngineeringExpressionFunctions.delta()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionStringDollar}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> dollar() {
        return SpreadsheetExpressionFunctionStringDollar.INSTANCE;
    }

    /**
     * {@see NumberExpressionFunctions#e}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> e() {
        return fixName(
            NumberExpressionFunctions.e()
        );
    }

    /**
     * {@see NetExpressionFunctions.emailAddress}
     */
    public static ExpressionFunction<EmailAddress, SpreadsheetExpressionEvaluationContext> emailAddress() {
        return fixName(
            NetExpressionFunctions.emailAddress()
        );
    }

    /**
     * {@see walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions#error}
     */
    public static ExpressionFunction<SpreadsheetError, SpreadsheetExpressionEvaluationContext> error() {
        return Cast.to(
            walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.error()
        );
    }

    /**
     * {@see ExpressionFunctions#eval()}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> eval() {
        return fixName(
            ExpressionFunctions.eval()
        );
    }

    /**
     * {@see NumberExpressionFunctions#even}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> even() {
        return fixName(
            NumberExpressionFunctions.even()
        );
    }

    /**
     * {@see StringExpressionFunctions#equalsCaseSensitive}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> exact() {
        return EXACT;
    }

    private final static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> EXACT = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>equalsCaseSensitive()
        .setName(functionName("exact"));

    /**
     * {@see TerminalExpressionFunctions#exit}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> exit() {
        return fixName(
            TerminalExpressionFunctions.exit()
        );
    }

    /**
     * {@see NumberExpressionFunctions#exp}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> exp() {
        return fixName(
            NumberExpressionFunctions.exp()
        );
    }

    /**
     * {@see BooleanExpressionFunctions#falseFunction}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> falseFunction() {
        return fixName(
            BooleanExpressionFunctions.falseFunction()
        );
    }

    /**
     * {@see StorageShared2NativeFile}
     */
    @GwtIncompatible
    public static ExpressionFunction<Storage<SpreadsheetExpressionEvaluationContext>, SpreadsheetExpressionEvaluationContext> fileStorage() {
        return FILE_STORAGE;
    }

    @GwtIncompatible
    private final static ExpressionFunction<Storage<SpreadsheetExpressionEvaluationContext>, SpreadsheetExpressionEvaluationContext> FILE_STORAGE = StorageExpressionFunctions.<SpreadsheetExpressionEvaluationContext>fileStorage()
        .setName(
            functionName("fileStorage")
        );

    /**
     * {@see SpreadsheetExpressionFunctionObjectFind}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> find() {
        return SpreadsheetExpressionFunctionObjectFind.INSTANCE;
    }

    /**
     * {@see NumberExpressionFunctions#fixed()}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> fixed() {
        return fixName(
            NumberExpressionFunctions.fixed()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#floor}
     */
    public static ExpressionFunction<Flag, SpreadsheetExpressionEvaluationContext> flag() {
        return fixName(
            TreeTextExpressionFunctions.flag()
        );
    }

    /**
     * {@see NumberExpressionFunctions#floor}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> floor() {
        return fixName(
            NumberExpressionFunctions.floor()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionStringFormulaText}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> formulaText() {
        return SpreadsheetExpressionFunctionStringFormulaText.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionTextNodeFormatValue}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> formatValue() {
        return SpreadsheetExpressionFunctionTextNodeFormatValue.INSTANCE;
    }

    /**
     * {@see ColorExpressionFunctions#getAlpha}
     */
    public static ExpressionFunction<AlphaRgbColorComponent, SpreadsheetExpressionEvaluationContext> getAlpha() {
        return fixName(
            ColorExpressionFunctions.getAlpha()
        );
    }

    /**
     * {@see ColorExpressionFunctions#getBlue}
     */
    public static ExpressionFunction<BlueRgbColorComponent, SpreadsheetExpressionEvaluationContext> getBlue() {
        return fixName(
            ColorExpressionFunctions.getBlue()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#getCharset}
     */
    public static ExpressionFunction<Charset, SpreadsheetExpressionEvaluationContext> getCharset() {
        return fixName(
            EnvironmentExpressionFunctions.getCharset()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#getCurrency}
     */
    public static ExpressionFunction<Currency, SpreadsheetExpressionEvaluationContext> getCurrency() {
        return fixName(
            EnvironmentExpressionFunctions.getCurrency()
        );
    }

    /**
     * {@see StorageExpressionFunctions#getCurrentWorkingDirectory()}
     */
    public static ExpressionFunction<StoragePath, SpreadsheetExpressionEvaluationContext> getCurrentWorkingDirectory() {
        return fixName(
            StorageExpressionFunctions.getCurrentWorkingDirectory()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionGetDateTimeSymbols}
     */
    public static ExpressionFunction<DateTimeSymbols, SpreadsheetExpressionEvaluationContext> getDateTimeSymbols() {
        return SpreadsheetExpressionFunctionGetDateTimeSymbols.INSTANCE;
    }
    
    /**
     * {@see SpreadsheetExpressionFunctionGetDecimalNumberSymbols}
     */
    public static ExpressionFunction<DecimalNumberSymbols, SpreadsheetExpressionEvaluationContext> getDecimalNumberSymbols() {
        return SpreadsheetExpressionFunctionGetDecimalNumberSymbols.INSTANCE;
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#getEnv}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> getEnv() {
        return fixName(
            EnvironmentExpressionFunctions.getEnv()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionGetFormatter}
     */
    public static ExpressionFunction<SpreadsheetFormatterSelector, SpreadsheetExpressionEvaluationContext> getFormatter() {
        return SpreadsheetExpressionFunctionGetFormatter.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionObjectGetFormatValue}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> getFormatValue() {
        return SpreadsheetExpressionFunctionObjectGetFormatValue.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionGetFormulaText}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> getFormulaText() {
        return SpreadsheetExpressionFunctionGetFormulaText.INSTANCE;
    }

    /**
     * {@see ColorExpressionFunctions#getGreen}
     */
    public static ExpressionFunction<GreenRgbColorComponent, SpreadsheetExpressionEvaluationContext> getGreen() {
        return fixName(
            ColorExpressionFunctions.getGreen()
        );
    }

    /**
     * {@see StorageExpressionFunctions#getHomeDirectory()}
     */
    public static ExpressionFunction<StoragePath, SpreadsheetExpressionEvaluationContext> getHomeDirectory() {
        return fixName(
            StorageExpressionFunctions.getHomeDirectory()
        );
    }
    
    /**
     * {@see NetExpressionFunctions#getHost}
     */
    public static ExpressionFunction<HostAddress, SpreadsheetExpressionEvaluationContext> getHost() {
        return fixName(
            NetExpressionFunctions.getHost()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#getIndentation}
     */
    public static ExpressionFunction<Indentation, SpreadsheetExpressionEvaluationContext> getIndentation() {
        return fixName(
            EnvironmentExpressionFunctions.getIndentation()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#getLineEnding}
     */
    public static ExpressionFunction<LineEnding, SpreadsheetExpressionEvaluationContext> getLineEnding() {
        return fixName(
            EnvironmentExpressionFunctions.getLineEnding()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#getLocale}
     */
    public static ExpressionFunction<Locale, SpreadsheetExpressionEvaluationContext> getLocale() {
        return fixName(
            EnvironmentExpressionFunctions.getLocale()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionGetParser}
     */
    public static ExpressionFunction<SpreadsheetParserSelector, SpreadsheetExpressionEvaluationContext> getParser() {
        return SpreadsheetExpressionFunctionGetParser.INSTANCE;
    }

    /**
     * {@see ColorExpressionFunctions#getRed}
     */
    public static ExpressionFunction<RedRgbColorComponent, SpreadsheetExpressionEvaluationContext> getRed() {
        return fixName(
            ColorExpressionFunctions.getRed()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetIdGet}
     */
    public static ExpressionFunction<SpreadsheetId, SpreadsheetExpressionEvaluationContext> getSpreadsheetId() {
        return SpreadsheetExpressionFunctionSpreadsheetIdGet.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataValueGet}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> getSpreadsheetMetadataValue() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataValueGet.INSTANCE;
    }

    /**
     * {@see TreeTextExpressionFunctions#getStyle}
     */
    public static ExpressionFunction<TextStyle, SpreadsheetExpressionEvaluationContext> getStyle() {
        return fixName(
            TreeTextExpressionFunctions.getStyle()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#getTextNode}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> getTextNode() {
        return fixName(
            TreeTextExpressionFunctions.getTextNode()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#getTimeOffset}
     */
    public static ExpressionFunction<ZoneOffset, SpreadsheetExpressionEvaluationContext> getTimeOffset() {
        return fixName(
            EnvironmentExpressionFunctions.getTimeOffset()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#getUser}
     */
    public static ExpressionFunction<EmailAddress, SpreadsheetExpressionEvaluationContext> getUser() {
        return fixName(
            EnvironmentExpressionFunctions.getUser()
        );
    }

    /**
     * {@link ValidatorExpressionFunctions#getValidator}
     */
    public static ExpressionFunction<ValidatorSelector, SpreadsheetExpressionEvaluationContext> getValidator() {
        return fixName(
            ValidatorExpressionFunctions.getValidator()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionGetValue}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> getValue() {
        return SpreadsheetExpressionFunctionGetValue.INSTANCE;
    }

    /**
     * {@see EngineeringExpressionFunctions#hex2bin}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> hex2bin() {
        return fixName(
            EngineeringExpressionFunctions.hex2bin()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#hex2dec}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> hex2dec() {
        return fixName(
            EngineeringExpressionFunctions.hex2dec()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#hex2oct}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> hex2oct() {
        return fixName(
            EngineeringExpressionFunctions.hex2oct()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#hour}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> hour() {
        return fixName(
            DateTimeExpressionFunctions.hour()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#hyperlink}
     */
    public static ExpressionFunction<Hyperlink, SpreadsheetExpressionEvaluationContext> hyperlink() {
        return fixName(
            TreeTextExpressionFunctions.hyperlink()
        );
    }

    /**
     * {@see BooleanExpressionFunctions#ifFunction}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> ifFunction() {
        return fixName(
            BooleanExpressionFunctions.ifFunction()
        );
    }

    /**
     * {@see BooleanExpressionFunctions#ifs}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> ifs() {
        return fixName(
            BooleanExpressionFunctions.ifs()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#image}
     */
    public static ExpressionFunction<Image, SpreadsheetExpressionEvaluationContext> image() {
        return fixName(
            TreeTextExpressionFunctions.image()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionIndirect}
     */
    public static ExpressionFunction<SpreadsheetCellReference, SpreadsheetExpressionEvaluationContext> indirect() {
        return SpreadsheetExpressionFunctionIndirect.INSTANCE;
    }

    /**
     * {@see NumberExpressionFunctions#intFunction}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> intFunction() {
        return fixName(
            NumberExpressionFunctions.intFunction()
        );
    }

    /**
     * {@see ColorExpressionFunctions.#invertColor}
     */
    public static ExpressionFunction<Color, SpreadsheetExpressionEvaluationContext> invertColor() {
        return fixName(
            ColorExpressionFunctions.invertColor()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsBlank}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isBlank() {
        return SpreadsheetExpressionFunctionBooleanIsBlank.INSTANCE;
    }

    /**
     * {@see DateTimeExpressionFunctions#isDate}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isDate() {
        return fixName(
            DateTimeExpressionFunctions.isDate()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsErrErrorNa#isErr}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isErr() {
        return SpreadsheetExpressionFunctionBooleanIsErrErrorNa.isErr();
    }

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsErrErrorNa#isError}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isError() {
        return SpreadsheetExpressionFunctionBooleanIsErrErrorNa.isError();
    }

    /**
     * {@see NumberExpressionFunctions#isEven}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isEven() {
        return fixName(
            NumberExpressionFunctions.isEven()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsFormula}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isFormula() {
        return SpreadsheetExpressionFunctionBooleanIsFormula.INSTANCE;
    }

    /**
     * {@see BooleanExpressionFunctions#isBoolean}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isLogical() {
        return IS_LOGICAL;
    }

    private final static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> IS_LOGICAL = BooleanExpressionFunctions.<SpreadsheetExpressionEvaluationContext>isBoolean()
        .setName(functionName("isLogical"));

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsErrErrorNa#isNs}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isNa() {
        return SpreadsheetExpressionFunctionBooleanIsErrErrorNa.isNa();
    }

    /**
     * {@see StringExpressionFunctions#isNonText}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isNonText() {
        return fixName(
            StringExpressionFunctions.isNonText()
        );
    }

    /**
     * {@see BooleanExpressionFunctions#isNull}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isNull() {
        return fixName(
            BooleanExpressionFunctions.isNull()
        );
    }

    /**
     * {@see NumberExpressionFunctions#isNumber}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isNumber() {
        return fixName(
            NumberExpressionFunctions.isNumber()
        );
    }

    /**
     * {@see NumberExpressionFunctions#isOdd}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isOdd() {
        return fixName(
            NumberExpressionFunctions.isOdd()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions.isoWeekNum}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> isoWeekNum() {
        return fixName(
            DateTimeExpressionFunctions.isoWeekNum()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionBooleanIsRef}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isRef() {
        return SpreadsheetExpressionFunctionBooleanIsRef.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#isText}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> isText() {
        return fixName(
            StringExpressionFunctions.isText()
        );
    }

    /**
     * {@see JsonNodeExpressionFunctions#json}
     */
    public static ExpressionFunction<JsonNode, SpreadsheetExpressionEvaluationContext> json() {
        return fixName(
            JsonNodeExpressionFunctions.json()
        );
    }

    /**
     * {@see JsonNodeExpressionFunctions#jsonPointer}
     */
    public static ExpressionFunction<JsonPointer, SpreadsheetExpressionEvaluationContext> jsonPointer() {
        return fixName(
            JsonNodeExpressionFunctions.jsonPointer()
        );
    }

    /**
     * {@see JsonNodeExpressionFunctions#jsonPointerEval}
     */
    public static ExpressionFunction<JsonNode, SpreadsheetExpressionEvaluationContext> jsonPointerEval() {
        return fixName(
            JsonNodeExpressionFunctions.jsonPointerEval()
        );
    }
    
    /**
     * {@see JsonNodeExpressionFunctions#jsonSelector}
     */
    public static ExpressionFunction<JsonSelector, SpreadsheetExpressionEvaluationContext> jsonSelector() {
        return fixName(
            JsonNodeExpressionFunctions.jsonSelector()
        );
    }

    /**
     * {@see JsonNodeExpressionFunctions#jsonSelector}
     */
    public static ExpressionFunction<List<JsonNode>, SpreadsheetExpressionEvaluationContext> jsonSelectorEval() {
        return fixName(
            JsonNodeExpressionFunctions.jsonSelectorEval()
        );
    }

    /**
     * {@see JsonNodeExpressionFunctions#jsonText}
     */
    public static ExpressionFunction<MultiLineText, SpreadsheetExpressionEvaluationContext> jsonText() {
        return fixName(
            JsonNodeExpressionFunctions.jsonText()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionLambda}
     */
    public static ExpressionFunction<ExpressionFunction<?, SpreadsheetExpressionEvaluationContext>, SpreadsheetExpressionEvaluationContext> lambda() {
        return SpreadsheetExpressionFunctionLambda.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#left}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> left() {
        return fixName(
            StringExpressionFunctions.left()
        );
    }

    /**
     * {@see StringExpressionFunctions#stringLength}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> len() {
        return LEN;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> LEN = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>stringLength()
        .setName(
            functionName("len")
        );

    /**
     * {@see SpreadsheetExpressionFunctionObjectLet}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> let() {
        return SpreadsheetExpressionFunctionObjectLet.INSTANCE;
    }

    /**
     * {@link ExpressionFunctions#list()}
     */
    public static ExpressionFunction<List<?>, SpreadsheetExpressionEvaluationContext> list() {
        return fixName(
            ExpressionFunctions.list()
        );
    }

    /**
     * {@link ExpressionFunctions#listNonNull()}
     */
    public static ExpressionFunction<List<?>, SpreadsheetExpressionEvaluationContext> listNonNull() {
        return fixName(
            ExpressionFunctions.listNonNull()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageList}
     */
    public static ExpressionFunction<StorageValueInfoList, SpreadsheetExpressionEvaluationContext> listStorage() {
        return fixName(
            StorageExpressionFunctions.listStorage()
        );
    }

    /**
     * {@see NumberExpressionFunctions#ln}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> ln() {
        return fixName(
            NumberExpressionFunctions.ln()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataLoad}
     */
    public static ExpressionFunction<SpreadsheetMetadata, SpreadsheetExpressionEvaluationContext> loadSpreadsheetMetadata() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataLoad.INSTANCE;
    }

    /**
     * {@see ExpressionFunctions#locale}
     */
    public static ExpressionFunction<Locale, SpreadsheetExpressionEvaluationContext> locale() {
        return fixName(
            ExpressionFunctions.locale()
        );
    }

    /**
     * {@see ExpressionFunctions#localeLanguageTag}
     */
    public static ExpressionFunction<LocaleLanguageTag, SpreadsheetExpressionEvaluationContext> localeLanguageTag() {
        return fixName(
            ExpressionFunctions.localeLanguageTag()
        );
    }

    /**
     * {@see NumberExpressionFunctions#log}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> log() {
        return fixName(
            NumberExpressionFunctions.log()
        );
    }

    /**
     * {@see NumberExpressionFunctions#log10}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> log10() {
        return fixName(
            NumberExpressionFunctions.log10()
        );
    }

    /**
     * {@see ExpressionFunctions#loggingLevel}
     */
    public static ExpressionFunction<LoggingLevel, SpreadsheetExpressionEvaluationContext> loggingLevel() {
        return fixName(
            ExpressionFunctions.loggingLevel()
        );
    }

    /**
     * {@link ExpressionFunctions#error}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> logError() {
        return fixName(
            ExpressionFunctions.error()
        ).setName(
            functionName("logError")
        );
    }
    
    /**
     * {@link ExpressionFunctions#info}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> logInfo() {
        return fixName(
            ExpressionFunctions.info()
        ).setName(
            functionName("logInfo")
        );
    }

    /**
     * {@see ExpressionFunctions#log}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> logMessage() {
        return fixName(
            ExpressionFunctions.log()
        ).setName(
            functionName("logMessage")
        );
    }

    /**
     * {@link ExpressionFunctions#warn}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> logWarn() {
        return fixName(
            ExpressionFunctions.warn()
        ).setName(
            functionName("logWarn")
        );
    }
    
    /**
     * {@see StringExpressionFunctions#lower}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> lower() {
        return LOWER;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> LOWER = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>lowerCase()
        .setName(
            functionName("lower")
        );

    /**
     * {@see TreeTextExpressionFunctions#margin}
     */
    public static ExpressionFunction<Margin, SpreadsheetExpressionEvaluationContext> margin() {
        return fixName(
            TreeTextExpressionFunctions.margin()
        );
    }
    
    /**
     * {@see StatExpressionFunctions#max}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> max() {
        return fixName(
            StatExpressionFunctions.max()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberIf.maxIf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> maxIf() {
        return SpreadsheetExpressionFunctionNumberIf.maxIf();
    }

    /**
     * {@see StorageShared2TreeMapStore}
     */
    public static ExpressionFunction<Storage<SpreadsheetExpressionEvaluationContext>, SpreadsheetExpressionEvaluationContext> memoryStorage() {
        return MEMORY_STORAGE;
    }

    private final static ExpressionFunction<Storage<SpreadsheetExpressionEvaluationContext>, SpreadsheetExpressionEvaluationContext> MEMORY_STORAGE = StorageExpressionFunctions.<SpreadsheetExpressionEvaluationContext>treeMapStorage()
        .setName(
            functionName("memoryStorage")
        );

    /**
     * {@see TreeTextExpressionFunctions#mergeStyle}
     */
    public static ExpressionFunction<Styleable, SpreadsheetExpressionEvaluationContext> mergeStyle() {
        return fixName(
            TreeTextExpressionFunctions.mergeStyle()
        );
    }

    /**
     * {@see StringExpressionFunctions#mid}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> mid() {
        return fixName(
            StringExpressionFunctions.mid()
        );
    }

    /**
     * {@see StatExpressionFunctions#min}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> min() {
        return fixName(
            StatExpressionFunctions.min()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberIf.minIf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> minIf() {
        return SpreadsheetExpressionFunctionNumberIf.minIf();
    }

    /**
     * {@see DateTimeExpressionFunctions#minute}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> minute() {
        return fixName(
            DateTimeExpressionFunctions.minute()
        );
    }

    /**
     * {@see ColorExpressionFunctions.#mixColor}
     */
    public static ExpressionFunction<Color, SpreadsheetExpressionEvaluationContext> mixColor() {
        return fixName(
            ColorExpressionFunctions.mixColor()
        );
    }

    /**
     * {@see NumberExpressionFunctions#mod}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> mod() {
        return fixName(
            NumberExpressionFunctions.mod()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#month}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> month() {
        return fixName(
            DateTimeExpressionFunctions.month()
        );
    }

    /**
     * {@see StorageExpressionFunctionMount}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> mountStorage() {
        return MOUNT;
    }

    private final static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> MOUNT = fixName(
        StorageExpressionFunctions.mountStorage()
    );

    /**
     * {@see StorageExpressionFunctionMountPoints}
     */
    public static ExpressionFunction<List<StorageMountPoint<SpreadsheetExpressionEvaluationContext>>, SpreadsheetExpressionEvaluationContext> mountPoints() {
        return MOUNT_POINTS;
    }

    private final static ExpressionFunction<List<StorageMountPoint<SpreadsheetExpressionEvaluationContext>>, SpreadsheetExpressionEvaluationContext> MOUNT_POINTS = StorageExpressionFunctions.<SpreadsheetExpressionEvaluationContext>mountPoints()
        .setName(
            functionName("mountPoints")
        );

    /**
     * {@see SpreadsheetExpressionFunctionNextEmptyColumn#not}
     */
    public static ExpressionFunction<SpreadsheetColumnReference, SpreadsheetExpressionEvaluationContext> nextEmptyColumn() {
        return SpreadsheetExpressionFunctionNextEmptyColumn.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionNextEmptyRow}
     */
    public static ExpressionFunction<SpreadsheetRowReference, SpreadsheetExpressionEvaluationContext> nextEmptyRow() {
        return SpreadsheetExpressionFunctionNextEmptyRow.INSTANCE;
    }

    /**
     * {@see BooleanExpressionFunctions#not}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> not() {
        return fixName(
            BooleanExpressionFunctions.not()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#now}
     */
    public static ExpressionFunction<LocalDateTime, SpreadsheetExpressionEvaluationContext> now() {
        return fixName(
            DateTimeExpressionFunctions.now()
        );
    }

    /**
     * {@see ExpressionFunctions#nullFunction}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> nullFunction() {
        return fixName(
            ExpressionFunctions.nullFunction()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberValue}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> numberValue() {
        return SpreadsheetExpressionFunctionNumberValue.INSTANCE;
    }

    /**
     * {@see EngineeringExpressionFunctions#oct2bin}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> oct2bin() {
        return fixName(
            EngineeringExpressionFunctions.oct2bin()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#oct2dec}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> oct2dec() {
        return fixName(
            EngineeringExpressionFunctions.oct2dec()
        );
    }

    /**
     * {@see EngineeringExpressionFunctions#oct2hex}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> oct2hex() {
        return fixName(
            EngineeringExpressionFunctions.oct2hex()
        );
    }

    /**
     * {@see NumberExpressionFunctions#odd}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> odd() {
        return fixName(
            NumberExpressionFunctions.odd()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionOffset}
     */
    public static ExpressionFunction<SpreadsheetExpressionReference, SpreadsheetExpressionEvaluationContext> offset() {
        return SpreadsheetExpressionFunctionOffset.INSTANCE;
    }

    /**
     * {@see BooleanExpressionFunctions#or}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> or() {
        return fixName(
            BooleanExpressionFunctions.or()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#padding}
     */
    public static ExpressionFunction<Padding, SpreadsheetExpressionEvaluationContext> padding() {
        return fixName(
            TreeTextExpressionFunctions.padding()
        );
    }

    /**
     * {@see NumberExpressionFunctions#pi}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> pi() {
        return fixName(
            NumberExpressionFunctions.pi()
        );
    }

    /**
     * {@see TerminalExpressionFunctions#print}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> print() {
        return fixName(
            TerminalExpressionFunctions.print()
        );
    }

    /**
     * {@see TerminalExpressionFunctions#printEnv}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> printEnv() {
        return fixName(
            TerminalExpressionFunctions.printEnv()
        );
    }

    /**
     * {@see TerminalExpressionFunctions#println}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> println() {
        return fixName(
            TerminalExpressionFunctions.println()
        );
    }

    /**
     * {@see NumberExpressionFunctions#product}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> product() {
        return fixName(
            NumberExpressionFunctions.product()
        );
    }

    /**
     * {@see StringExpressionFunctions#proper}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> proper() {
        return fixName(
            StringExpressionFunctions.proper()
        );
    }

    /**
     * {@see NumberExpressionFunctions#quotient}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> quotient() {
        return fixName(
            NumberExpressionFunctions.quotient()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#radians}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> radians() {
        return fixName(
            NumberTrigonometryExpressionFunctions.radians()
        );
    }

    /**
     * {@see NumberExpressionFunctions#random}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> rand() {
        return RAND;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> RAND = NumberExpressionFunctions.<SpreadsheetExpressionEvaluationContext>random()
        .setName(functionName("rand"));

    /**
     * {@see NumberExpressionFunctions#randomBetween}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> randBetween() {
        return RANDBETWEEN;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> RANDBETWEEN = NumberExpressionFunctions.<SpreadsheetExpressionEvaluationContext>randomBetween()
        .setName(functionName("randBetween"));

    /**
     * {@see TerminalExpressionFunctions#readLine}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> readLine() {
        return fixName(
            TerminalExpressionFunctions.readLine()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageRead}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> readStorage() {
        return fixName(
            StorageExpressionFunctions.readStorage()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageReadText}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> readStorageText() {
        return fixName(
            StorageExpressionFunctions.readStorageText()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#removeEnv}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> removeEnv() {
        return fixName(
            EnvironmentExpressionFunctions.removeEnv()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataValueRemove}
     */
    public static ExpressionFunction<SpreadsheetMetadata, SpreadsheetExpressionEvaluationContext> removeSpreadsheetMetadataValue() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataValueRemove.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#replace}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> replace() {
        return fixName(
            StringExpressionFunctions.replace()
        );
    }

    /**
     * {@see StringExpressionFunctions#rept}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> rept() {
        return REPT;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> REPT = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>repeat()
        .setName(functionName("rept"));

    /**
     * {@see StringExpressionFunctions#right}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> right() {
        return fixName(
            StringExpressionFunctions.right()
        );
    }

    /**
     * {@see NumberExpressionFunctions#roman}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> roman() {
        return fixName(
            NumberExpressionFunctions.roman()
        );
    }

    /**
     * {@see NumberExpressionFunctions#roundHalf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> round() {
        return ROUND;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> ROUND = NumberExpressionFunctions.<SpreadsheetExpressionEvaluationContext>roundHalf()
        .setName(functionName("round"));

    /**
     * {@see NumberExpressionFunctions#roundDown}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> roundDown() {
        return fixName(
            NumberExpressionFunctions.roundDown()
        );
    }

    /**
     * {@see NumberExpressionFunctions#roundUp}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> roundUp() {
        return fixName(
            NumberExpressionFunctions.roundUp()
        );
    }

    /**
     * {@see SSpreadsheetExpressionFunctionNumberColumnOrRow#ROW}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> row() {
        return SpreadsheetExpressionFunctionNumberColumnOrRow.ROW;
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberColumnsOrRows.ROWS}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> rows() {
        return SpreadsheetExpressionFunctionNumberColumnsOrRows.ROWS;
    }

    /**
     * {@see StorageExpressionFunctions#runScript}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> runScript() {
        return fixName(
            StorageExpressionFunctions.runScript()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataSave}
     */
    public static ExpressionFunction<SpreadsheetMetadata, SpreadsheetExpressionEvaluationContext> saveSpreadsheetMetadata() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataSave.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#searchCaseInsensitive}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> search() {
        return SEARCH;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> SEARCH = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>searchCaseInsensitive()
        .setName(functionName("search"));

    /**
     * {@see DateTimeExpressionFunctions#second}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> second() {
        return fixName(
            DateTimeExpressionFunctions.second()
        );
    }

    /**
     * {@see ColorExpressionFunctions.setAlpha()}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> setAlpha() {
        return fixName(
            ColorExpressionFunctions.setAlpha()
        );
    }

    /**
     * {@see ColorExpressionFunctions.setBlue()}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> setBlue() {
        return fixName(
            ColorExpressionFunctions.setBlue()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setCharset}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setCharset() {
        return fixName(
            EnvironmentExpressionFunctions.setCharset()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setCurrency}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setCurrency() {
        return fixName(
            EnvironmentExpressionFunctions.setCurrency()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setCurrentWorkingDirectory}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setCurrentWorkingDirectory() {
        return fixName(
            StorageExpressionFunctions.setCurrentWorkingDirectory()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions.setEnv()}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> setEnv() {
        return fixName(
            EnvironmentExpressionFunctions.setEnv()
        );
    }

    /**
     * {@see ColorExpressionFunctions.setGreen()}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> setGreen() {
        return fixName(
            ColorExpressionFunctions.setGreen()
        );
    }


    /**
     * {@see EnvironmentExpressionFunctions#setHomeDirectory}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setHomeDirectory() {
        return fixName(
            StorageExpressionFunctions.setHomeDirectory()
        );
    }
    
    /**
     * {@see NetExpressionFunctions#setHost}
     */
    public static ExpressionFunction<HasHostAddress, SpreadsheetExpressionEvaluationContext> setHost() {
        return fixName(
            NetExpressionFunctions.setHost()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setIndentation}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setIndentation() {
        return fixName(
            EnvironmentExpressionFunctions.setIndentation()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#setLineEnding}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setLineEnding() {
        return fixName(
            EnvironmentExpressionFunctions.setLineEnding()
        );
    }
    
    /**
     * {@see EnvironmentExpressionFunctions#setLocale}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setLocale() {
        return fixName(
            EnvironmentExpressionFunctions.setLocale()
        );
    }

    /**
     * {@see ColorExpressionFunctions.setRed()}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> setRed() {
        return fixName(
            ColorExpressionFunctions.setRed()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetIdSet}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setSpreadsheetId() {
        return SpreadsheetExpressionFunctionSpreadsheetIdSet.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionSpreadsheetMetadataValueSet}
     */
    public static ExpressionFunction<SpreadsheetMetadata, SpreadsheetExpressionEvaluationContext> setSpreadsheetMetadataValue() {
        return SpreadsheetExpressionFunctionSpreadsheetMetadataValueSet.INSTANCE;
    }

    /**
     * {@see TreeTextExpressionFunctions#setStyle}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> setStyle() {
        return fixName(
            TreeTextExpressionFunctions.setStyle()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#setText}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> setText() {
        return fixName(
            TreeTextExpressionFunctions.setText()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setTimeOffset}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setTimeOffset() {
        return fixName(
            EnvironmentExpressionFunctions.setTimeOffset()
        );
    }

    /**
     * {@see EnvironmentExpressionFunctions#setUser}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> setUser() {
        return fixName(
            EnvironmentExpressionFunctions.setUser()
        );
    }
    
    /**
     * {@see TerminalExpressionFunctions#shell}
     */
    public static ExpressionFunction<Integer, SpreadsheetExpressionEvaluationContext> shell() {
        return fixName(
            TerminalExpressionFunctions.shell()
        );
    }

    /**
     * {@see NumberExpressionFunctions#sign}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sign() {
        return fixName(
            NumberExpressionFunctions.sign()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#sin}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sin() {
        return fixName(
            NumberTrigonometryExpressionFunctions.sin()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#sinh}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sinh() {
        return fixName(
            NumberTrigonometryExpressionFunctions.sinh()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionUrlSpreadsheetUrl}
     */
    public static ExpressionFunction<Url, SpreadsheetExpressionEvaluationContext> spreadsheetUrl() {
        return SpreadsheetExpressionFunctionUrlSpreadsheetUrl.INSTANCE;
    }

    /**
     * {@see NumberExpressionFunctions#sqrt}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sqrt() {
        return fixName(
            NumberExpressionFunctions.sqrt()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#style}
     */
    public static ExpressionFunction<TextStyle, SpreadsheetExpressionEvaluationContext> style() {
        return fixName(
            TreeTextExpressionFunctions.style()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styleGet}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> styleGet() {
        return fixName(
            TreeTextExpressionFunctions.styleGet()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styleRemove}
     */
    public static ExpressionFunction<Styleable, SpreadsheetExpressionEvaluationContext> styleRemove() {
        return fixName(
            TreeTextExpressionFunctions.styleRemove()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styleRemoveIf}
     */
    public static ExpressionFunction<Styleable, SpreadsheetExpressionEvaluationContext> styleRemoveIf() {
        return fixName(
            TreeTextExpressionFunctions.styleRemoveIf()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styleReplaceIf}
     */
    public static ExpressionFunction<Styleable, SpreadsheetExpressionEvaluationContext> styleReplaceIf() {
        return fixName(
            TreeTextExpressionFunctions.styleReplaceIf()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styleSet}
     */
    public static ExpressionFunction<Styleable, SpreadsheetExpressionEvaluationContext> styleSet() {
        return fixName(
            TreeTextExpressionFunctions.styleSet()
        );
    }

    /**
     * {@see TreeTextExpressionFunctions#styledText}
     */
    public static ExpressionFunction<TextNode, SpreadsheetExpressionEvaluationContext> styledText() {
        return fixName(
            TreeTextExpressionFunctions.styledText()
        );
    }

    /**
     * {@see StringExpressionFunctions#substitute}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> substitute() {
        return fixName(
            StringExpressionFunctions.substitute()
        );
    }

    /**
     * {@see StatExpressionFunctions#sum}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sum() {
        return fixName(
            StatExpressionFunctions.sum()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberIf#sumIf}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> sumIf() {
        return SpreadsheetExpressionFunctionNumberIf.sumIf();
    }

    /**
     * {@see BooleanExpressionFunctions#switchFunction}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> switchFunction() {
        return fixName(
            BooleanExpressionFunctions.switchFunction()
        );
    }

    /**
     * {@see StringExpressionFunctions#t}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> t() {
        return fixName(
            StringExpressionFunctions.t()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#tan}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> tan() {
        return fixName(
            NumberTrigonometryExpressionFunctions.tan()
        );
    }

    /**
     * {@see NumberTrigonometryExpressionFunctions#tanh}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> tanh() {
        return fixName(
            NumberTrigonometryExpressionFunctions.tanh()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionStringTemplate#INSTANCE}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> template() {
        return SpreadsheetExpressionFunctionStringTemplate.INSTANCE;
    }

    /**
     * {@see SpreadsheetExpressionFunctionStringText#INSTANCE}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> text() {
        return SpreadsheetExpressionFunctionStringText.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#textJoin}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> textJoin() {
        return TEXTJOIN;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> TEXTJOIN = fixName(
        StringExpressionFunctions.textJoin()
    );

    /**
     * {@see SpreadsheetExpressionFunctionBooleanTextMatch}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> textMatch() {
        return SpreadsheetExpressionFunctionBooleanTextMatch.INSTANCE;
    }

    /**
     * {@see DateTimeExpressionFunctions#time}
     */
    public static ExpressionFunction<LocalTime, SpreadsheetExpressionEvaluationContext> time() {
        return fixName(
            DateTimeExpressionFunctions.time()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#today}
     */
    public static ExpressionFunction<LocalDate, SpreadsheetExpressionEvaluationContext> today() {
        return fixName(
            DateTimeExpressionFunctions.today()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toGray}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> toGray() {
        return fixName(
            ColorExpressionFunctions.toGray()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toHslColor}
     */
    public static ExpressionFunction<HslColor, SpreadsheetExpressionEvaluationContext> toHslColor() {
        return fixName(
            ColorExpressionFunctions.toHslColor()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toHsvColor}
     */
    public static ExpressionFunction<HsvColor, SpreadsheetExpressionEvaluationContext> toHsvColor() {
        return fixName(
            ColorExpressionFunctions.toHsvColor()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toRgbColor}
     */
    public static ExpressionFunction<RgbColor, SpreadsheetExpressionEvaluationContext> toRgbColor() {
        return fixName(
            ColorExpressionFunctions.toRgbColor()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toRgbHexString}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> toRgbHexString() {
        return fixName(
            ColorExpressionFunctions.toRgbHexString()
        );
    }

    /**
     * {@see ColorExpressionFunctions#toWebColorName}
     */
    public static ExpressionFunction<WebColorName, SpreadsheetExpressionEvaluationContext> toWebColorName() {
        return fixName(
            ColorExpressionFunctions.toWebColorName()
        );
    }

    /**
     * {@see TreeExpressionFunctionTreeText}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> treeText() {
        return fixName(
            ExpressionFunctions.treeText()
        );
    }

    /**
     * {@see StringExpressionFunctions#trim}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> trim() {
        return TRIM;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> TRIM = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>spaceTrim()
        .setName(functionName("trim"));

    /**
     * {@see BooleanExpressionFunctions#trueFunction}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> trueFunction() {
        return fixName(
            BooleanExpressionFunctions.trueFunction()
        );
    }

    /**
     * {@see NumberExpressionFunctions#trunc}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> trunc() {
        return fixName(
            NumberExpressionFunctions.trunc()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionNumberType#INSTANCE}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> type() {
        return SpreadsheetExpressionFunctionNumberType.INSTANCE;
    }

    /**
     * {@see StringExpressionFunctions#character}
     */
    public static ExpressionFunction<Character, SpreadsheetExpressionEvaluationContext> unichar() {
        return UNICHAR;
    }

    private final static ExpressionFunction<Character, SpreadsheetExpressionEvaluationContext> UNICHAR = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>character()
        .setName(functionName("unichar"));

    /**
     * {@see StringExpressionFunctions#unicode}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> unicode() {
        return UNICODE;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> UNICODE = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>unicode()
        .setName(functionName("unicode"));

    /**
     * {@see StorageExpressionFunctionUnmount}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> unmountStorage() {
        return UNMOUNT;
    }

    private final static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> UNMOUNT = fixName(
        StorageExpressionFunctions.unmountStorage()
    );

    /**
     * {@see StringExpressionFunctions#upper}
     */
    public static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> upper() {
        return UPPER;
    }

    private final static ExpressionFunction<String, SpreadsheetExpressionEvaluationContext> UPPER = StringExpressionFunctions.<SpreadsheetExpressionEvaluationContext>upperCase()
        .setName(
            functionName("upper")
        );

    /**
     * {@see NetExpressionFunctions.url}
     */
    public static ExpressionFunction<Url, SpreadsheetExpressionEvaluationContext> url() {
        return fixName(
            NetExpressionFunctions.url()
        );
    }

    /**
     * {@see ValidatorExpressionFunctions#validationChoiceList}
     */
    public static ExpressionFunction<ValidationChoiceList, SpreadsheetExpressionEvaluationContext> validationChoiceList() {
        return fixName(
            ValidatorExpressionFunctions.validationChoiceList()
        );
    }

    /**
     * {@see SpreadsheetExpressionFunctionValidationError}
     */
    public static ExpressionFunction<ValidationError<SpreadsheetValidationReference>, SpreadsheetExpressionEvaluationContext> validationError() {
        return SpreadsheetExpressionFunctionValidationError.INSTANCE;
    }

    /**
     * {@see ValidatorExpressionFunctions#validationErrorIf}
     */
    public static ExpressionFunction<ValidationError<SpreadsheetValidationReference>, SpreadsheetExpressionEvaluationContext> validationErrorIf() {
        return fixName(
            ValidatorExpressionFunctions.validationErrorIf()
        );
    }

    /**
     * {@see ValidatorExpressionFunctions.validationValue}
     */
    public static ExpressionFunction<Object, SpreadsheetExpressionEvaluationContext> validationValue() {
        return fixName(
            ValidatorExpressionFunctions.validationValue()
        );
    }

    /**
     * {@see NumberExpressionFunctions#number}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> value() {
        return VALUE;
    }

    private final static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> VALUE = NumberExpressionFunctions.<SpreadsheetExpressionEvaluationContext>number()
        .setName(functionName("value"));

    /**
     * {@see ValidatorExpressionFunctions#valueTYpe}
     */
    public static ExpressionFunction<ValueType, SpreadsheetExpressionEvaluationContext> valueType() {
        return fixName(
            ValidatorExpressionFunctions.valueType()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#weekDay}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> weekDay() {
        return fixName(
            DateTimeExpressionFunctions.weekday()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#weekNum}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> weekNum() {
        return fixName(
            DateTimeExpressionFunctions.weekNum()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageWrite}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> writeStorage() {
        return fixName(
            StorageExpressionFunctions.writeStorage()
        );
    }

    /**
     * {@see StorageExpressionFunctions#storageWriteText}
     */
    public static ExpressionFunction<Void, SpreadsheetExpressionEvaluationContext> writeStorageText() {
        return fixName(
            StorageExpressionFunctions.writeStorageText()
        );
    }

    /**
     * {@see DateTimeExpressionFunctions#year}
     */
    public static ExpressionFunction<ExpressionNumber, SpreadsheetExpressionEvaluationContext> year() {
        return fixName(
            DateTimeExpressionFunctions.year()
        );
    }

    /**
     * {@see BooleanExpressionFunctions#xor}
     */
    public static ExpressionFunction<Boolean, SpreadsheetExpressionEvaluationContext> xor() {
        return fixName(
            BooleanExpressionFunctions.xor()
        );
    }

    private static boolean filterNonNullAndNotMissingCell(final Object value,
                                                          final SpreadsheetExpressionEvaluationContext context) {
        return null != value &&
            false == (value instanceof SpreadsheetError && ((SpreadsheetError) value).isMissingCell());
    }

    private static Optional<ExpressionFunctionName> functionName(final String name) {
        return Optional.of(
            walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.name(name)
        );
    }

    /**
     * This is necessary to ensure that all {@link ExpressionFunction#name()} have the correct {@link walkingkooka.text.CaseSensitivity}.
     */
    private static <T> ExpressionFunction<T, SpreadsheetExpressionEvaluationContext> fixName(final ExpressionFunction<T, SpreadsheetExpressionEvaluationContext> function) {
        return function.setName(
            function.name()
                .map(f -> f.setCaseSensitivity(walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY))
        );
    }

    /**
     * Stops creation
     */
    private SpreadsheetExpressionFunctions() {
        throw new UnsupportedOperationException();
    }
}
