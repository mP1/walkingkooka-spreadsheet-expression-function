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

package walkingkooka.spreadsheet.expression.function.provider;

import javaemul.internal.annotations.GwtIncompatible;
import walkingkooka.Cast;
import walkingkooka.collect.set.Sets;
import walkingkooka.net.Url;
import walkingkooka.reflect.PublicStaticHelper;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.function.SpreadsheetExpressionFunctions;
import walkingkooka.text.CaseSensitivity;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionAliasSet;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfo;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfoSet;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProvider;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProviders;

import java.util.Set;

/**
 * Provider getter.
 */
public final class SpreadsheetExpressionFunctionProviders extends SpreadsheetExpressionFunctionProvidersGwt implements PublicStaticHelper {

    public final static ExpressionFunctionInfoSet ALL = expressionFunctionProvider(walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY)
        .expressionFunctionInfos();

    public final static ExpressionFunctionAliasSet FIND = ALL.deleteIf(SpreadsheetExpressionFunctionProviders::filterColor)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterFormatting)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterMetadata)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterStyle)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterTerminal)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterValidation)
        .aliasSet();

    public final static ExpressionFunctionAliasSet FORMATTING = ALL.deleteIf(SpreadsheetExpressionFunctionProviders::filterMetadata)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterTerminal)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterValidation)
        .aliasSet();

    public final static ExpressionFunctionAliasSet FORMULA = ALL.deleteIf(SpreadsheetExpressionFunctionProviders::filterColor)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterFormatting)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterMetadata)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterStyle)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterTerminal)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterValidation)
        .aliasSet();

    public final static ExpressionFunctionAliasSet TERMINAL = ALL.aliasSet();

    public final static ExpressionFunctionAliasSet VALIDATION = ALL.deleteIf(SpreadsheetExpressionFunctionProviders::filterColor)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterFormatting)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterMetadata)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterStyle)
        .deleteIf(SpreadsheetExpressionFunctionProviders::filterTerminal)
        .aliasSet();

    private static boolean filterCell(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.startsWith("cell") ||
            name.equals("cell");
    }

    private static boolean filterColor(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.contains("color") ||
            name.contains("rgb") ||
            name.equals("setalpha") ||
            name.equals("setblue") ||
            name.equals("setgreen") ||
            name.equals("setred") ||
            name.equals("getalpha") ||
            name.equals("getblue") ||
            name.equals("getgreen") ||
            name.equals("getred") ||
            name.equals("togray");
    }

    private static boolean filterFormatting(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.equals("hyperlink") ||
            name.equals("image");
    }

    private static boolean filterMetadata(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.contains("metadata");
    }

    private static boolean filterStyle(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.contains("style");
    }

    private static boolean filterTerminal(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.equals("print") ||
            name.equalsIgnoreCase("printEnv") ||
            name.equals("println") ||
            name.equals("readline") ||
            name.equals("getenv") ||
            name.equals("exit") ||
            name.equals("shell");
    }

    private static boolean filterValidation(final ExpressionFunctionInfo info) {
        final String name = info.name()
            .value()
            .toLowerCase();
        return name.startsWith("nextempty") ||
            name.equals("validationchoicelist") ||
            name.startsWith("validationerror") || // validationError | validationErrorIf
            name.equals("validationvalue");
    }

    /**
     * An {@link ExpressionFunctionProvider} with all the functions in this project.
     */
    public static ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> expressionFunctionProvider(final CaseSensitivity nameCaseSensitivity) {
        final ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> expressionFunctionProvider;

        if (nameCaseSensitivity == CaseSensitivity.SENSITIVE) {
            if (null == caseSensitive) {
                caseSensitive = create(CaseSensitivity.SENSITIVE);
            }
            expressionFunctionProvider = caseSensitive;
        } else {
            if (null == caseInsensitive) {
                caseInsensitive = create(CaseSensitivity.INSENSITIVE);
            }
            expressionFunctionProvider = caseInsensitive;
        }

        return expressionFunctionProvider;
    }

    private static ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> caseSensitive;

    private static ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> caseInsensitive;

    /**
     * Factory that is called twice lazily once for each {@link CaseSensitivity}.
     */
    private static ExpressionFunctionProvider<SpreadsheetExpressionEvaluationContext> create(final CaseSensitivity nameCaseSensitivity) {
        return ExpressionFunctionProviders.basic(
            Url.parseAbsolute("https://github.com/mP1/walkingkooka-spreadsheet-expression-function/"),
            nameCaseSensitivity,
            Cast.to(
                nonGwtFunctions(
                    Sets.of(
                        SpreadsheetExpressionFunctions.abs(),
                        SpreadsheetExpressionFunctions.acos(),
                        SpreadsheetExpressionFunctions.address(),
                        SpreadsheetExpressionFunctions.and(),
                        SpreadsheetExpressionFunctions.asin(),
                        SpreadsheetExpressionFunctions.atan(),
                        SpreadsheetExpressionFunctions.average(),
                        SpreadsheetExpressionFunctions.averageIf(),
                        SpreadsheetExpressionFunctions.badge(),
                        SpreadsheetExpressionFunctions.base(),
                        SpreadsheetExpressionFunctions.bin2dec(),
                        SpreadsheetExpressionFunctions.bin2hex(),
                        SpreadsheetExpressionFunctions.bin2oct(),
                        SpreadsheetExpressionFunctions.bitAnd(),
                        SpreadsheetExpressionFunctions.bitOr(),
                        SpreadsheetExpressionFunctions.bitXor(),
                        SpreadsheetExpressionFunctions.border(),
                        SpreadsheetExpressionFunctions.ceil(),
                        SpreadsheetExpressionFunctions.cell(),
                        SpreadsheetExpressionFunctions.cellCurrency(),
                        SpreadsheetExpressionFunctions.cellDateTimeSymbols(),
                        SpreadsheetExpressionFunctions.cellDecimalNumberSymbols(),
                        SpreadsheetExpressionFunctions.cellOutput(),
                        SpreadsheetExpressionFunctions.cellFormatter(),
                        SpreadsheetExpressionFunctions.cellFormula(),
                        SpreadsheetExpressionFunctions.cellLocale(),
                        SpreadsheetExpressionFunctions.cellParser(),
                        SpreadsheetExpressionFunctions.cellStyle(),
                        SpreadsheetExpressionFunctions.cellValidator(),
                        SpreadsheetExpressionFunctions.cellValue(),
                        SpreadsheetExpressionFunctions.cellValueType(),
                        SpreadsheetExpressionFunctions.charFunction(),
                        SpreadsheetExpressionFunctions.choose(),
                        SpreadsheetExpressionFunctions.clean(),
                        SpreadsheetExpressionFunctions.code(),
                        SpreadsheetExpressionFunctions.color(),
                        SpreadsheetExpressionFunctions.column(),
                        SpreadsheetExpressionFunctions.columns(),
                        SpreadsheetExpressionFunctions.concat(),
                        SpreadsheetExpressionFunctions.cos(),
                        SpreadsheetExpressionFunctions.cosh(),
                        SpreadsheetExpressionFunctions.count(),
                        SpreadsheetExpressionFunctions.countA(),
                        SpreadsheetExpressionFunctions.countBlank(),
                        SpreadsheetExpressionFunctions.countIf(),
                        SpreadsheetExpressionFunctions.createSpreadsheetMetadata(),
                        SpreadsheetExpressionFunctions.currency(),
                        SpreadsheetExpressionFunctions.currencyCode(),
                        SpreadsheetExpressionFunctions.currencyValue(),
                        SpreadsheetExpressionFunctions.date(),
                        SpreadsheetExpressionFunctions.day(),
                        SpreadsheetExpressionFunctions.days(),
                        SpreadsheetExpressionFunctions.debug(),
                        SpreadsheetExpressionFunctions.decimal(),
                        SpreadsheetExpressionFunctions.dec2bin(),
                        SpreadsheetExpressionFunctions.dec2hex(),
                        SpreadsheetExpressionFunctions.dec2oct(),
                        SpreadsheetExpressionFunctions.degrees(),
                        SpreadsheetExpressionFunctions.deleteSpreadsheetMetadata(),
                        SpreadsheetExpressionFunctions.deleteStorage(),
                        SpreadsheetExpressionFunctions.delta(),
                        SpreadsheetExpressionFunctions.dollar(),
                        SpreadsheetExpressionFunctions.e(),
                        SpreadsheetExpressionFunctions.emailAddress(),
                        SpreadsheetExpressionFunctions.error(),
                        SpreadsheetExpressionFunctions.eval(),
                        SpreadsheetExpressionFunctions.even(),
                        SpreadsheetExpressionFunctions.exact(),
                        SpreadsheetExpressionFunctions.exit(),
                        SpreadsheetExpressionFunctions.exp(),
                        SpreadsheetExpressionFunctions.falseFunction(),
                        //SpreadsheetExpressionFunctions.fileStorage(), see #fileStorage below
                        SpreadsheetExpressionFunctions.find(),
                        SpreadsheetExpressionFunctions.fixed(),
                        SpreadsheetExpressionFunctions.flag(),
                        SpreadsheetExpressionFunctions.floor(),
                        SpreadsheetExpressionFunctions.formatValue(),
                        SpreadsheetExpressionFunctions.formulaText(),
                        SpreadsheetExpressionFunctions.getAlpha(),
                        SpreadsheetExpressionFunctions.getBlue(),
                        SpreadsheetExpressionFunctions.getCharset(),
                        SpreadsheetExpressionFunctions.getCurrency(),
                        SpreadsheetExpressionFunctions.getCurrentWorkingDirectory(),
                        SpreadsheetExpressionFunctions.getDateTimeSymbols(),
                        SpreadsheetExpressionFunctions.getDecimalNumberSymbols(),
                        SpreadsheetExpressionFunctions.getEnv(),
                        SpreadsheetExpressionFunctions.getGreen(),
                        SpreadsheetExpressionFunctions.getFormatter(),
                        SpreadsheetExpressionFunctions.getFormatValue(),
                        SpreadsheetExpressionFunctions.getFormulaText(),
                        SpreadsheetExpressionFunctions.getHomeDirectory(),
                        SpreadsheetExpressionFunctions.getHost(),
                        SpreadsheetExpressionFunctions.getIndentation(),
                        SpreadsheetExpressionFunctions.getLineEnding(),
                        SpreadsheetExpressionFunctions.getLocale(),
                        SpreadsheetExpressionFunctions.getParser(),
                        SpreadsheetExpressionFunctions.getRed(),
                        SpreadsheetExpressionFunctions.getSpreadsheetId(),
                        SpreadsheetExpressionFunctions.getSpreadsheetMetadataValue(),
                        SpreadsheetExpressionFunctions.getStyle(),
                        SpreadsheetExpressionFunctions.getTextNode(),
                        SpreadsheetExpressionFunctions.getTimeOffset(),
                        SpreadsheetExpressionFunctions.getUser(),
                        SpreadsheetExpressionFunctions.getValidator(),
                        SpreadsheetExpressionFunctions.getValue(),
                        SpreadsheetExpressionFunctions.hex2bin(),
                        SpreadsheetExpressionFunctions.hex2dec(),
                        SpreadsheetExpressionFunctions.hex2oct(),
                        SpreadsheetExpressionFunctions.hour(),
                        SpreadsheetExpressionFunctions.hyperlink(),
                        SpreadsheetExpressionFunctions.ifFunction(),
                        SpreadsheetExpressionFunctions.ifs(),
                        SpreadsheetExpressionFunctions.image(),
                        SpreadsheetExpressionFunctions.indirect(),
                        SpreadsheetExpressionFunctions.intFunction(),
                        SpreadsheetExpressionFunctions.invertColor(),
                        SpreadsheetExpressionFunctions.isBlank(),
                        SpreadsheetExpressionFunctions.isDate(),
                        SpreadsheetExpressionFunctions.isErr(),
                        SpreadsheetExpressionFunctions.isError(),
                        SpreadsheetExpressionFunctions.isEven(),
                        SpreadsheetExpressionFunctions.isFormula(),
                        SpreadsheetExpressionFunctions.isLogical(),
                        SpreadsheetExpressionFunctions.isNa(),
                        SpreadsheetExpressionFunctions.isNonText(),
                        SpreadsheetExpressionFunctions.isNull(),
                        SpreadsheetExpressionFunctions.isNumber(),
                        SpreadsheetExpressionFunctions.isOdd(),
                        SpreadsheetExpressionFunctions.isoWeekNum(),
                        SpreadsheetExpressionFunctions.isRef(),
                        SpreadsheetExpressionFunctions.isText(),
                        SpreadsheetExpressionFunctions.json(),
                        SpreadsheetExpressionFunctions.jsonPointer(),
                        SpreadsheetExpressionFunctions.jsonPointerEval(),
                        SpreadsheetExpressionFunctions.jsonSelector(),
                        SpreadsheetExpressionFunctions.jsonSelectorEval(),
                        SpreadsheetExpressionFunctions.jsonText(),
                        SpreadsheetExpressionFunctions.lambda(),
                        SpreadsheetExpressionFunctions.left(),
                        SpreadsheetExpressionFunctions.len(),
                        SpreadsheetExpressionFunctions.let(),
                        SpreadsheetExpressionFunctions.list(),
                        SpreadsheetExpressionFunctions.listNonNull(),
                        SpreadsheetExpressionFunctions.listStorage(),
                        SpreadsheetExpressionFunctions.ln(),
                        SpreadsheetExpressionFunctions.loadSpreadsheetMetadata(),
                        SpreadsheetExpressionFunctions.locale(),
                        SpreadsheetExpressionFunctions.localeLanguageTag(),
                        SpreadsheetExpressionFunctions.log(),
                        SpreadsheetExpressionFunctions.log10(),
                        SpreadsheetExpressionFunctions.loggingLevel(),
                        SpreadsheetExpressionFunctions.logError(),
                        SpreadsheetExpressionFunctions.logInfo(),
                        SpreadsheetExpressionFunctions.logMessage(),
                        SpreadsheetExpressionFunctions.logWarn(),
                        SpreadsheetExpressionFunctions.lower(),
                        SpreadsheetExpressionFunctions.margin(),
                        SpreadsheetExpressionFunctions.max(),
                        SpreadsheetExpressionFunctions.maxIf(),
                        SpreadsheetExpressionFunctions.memoryStorage(),
                        SpreadsheetExpressionFunctions.mergeStyle(),
                        SpreadsheetExpressionFunctions.mid(),
                        SpreadsheetExpressionFunctions.min(),
                        SpreadsheetExpressionFunctions.minIf(),
                        SpreadsheetExpressionFunctions.minute(),
                        SpreadsheetExpressionFunctions.mixColor(),
                        SpreadsheetExpressionFunctions.mod(),
                        SpreadsheetExpressionFunctions.month(),
                        SpreadsheetExpressionFunctions.mountStorage(),
                        SpreadsheetExpressionFunctions.mountPoints(),
                        SpreadsheetExpressionFunctions.nextEmptyColumn(),
                        SpreadsheetExpressionFunctions.nextEmptyRow(),
                        SpreadsheetExpressionFunctions.not(),
                        SpreadsheetExpressionFunctions.now(),
                        SpreadsheetExpressionFunctions.nullFunction(),
                        SpreadsheetExpressionFunctions.numberValue(),
                        SpreadsheetExpressionFunctions.oct2bin(),
                        SpreadsheetExpressionFunctions.oct2dec(),
                        SpreadsheetExpressionFunctions.oct2hex(),
                        SpreadsheetExpressionFunctions.odd(),
                        SpreadsheetExpressionFunctions.offset(),
                        SpreadsheetExpressionFunctions.or(),
                        SpreadsheetExpressionFunctions.padding(),
                        SpreadsheetExpressionFunctions.pi(),
                        SpreadsheetExpressionFunctions.print(),
                        SpreadsheetExpressionFunctions.printEnv(),
                        SpreadsheetExpressionFunctions.println(),
                        SpreadsheetExpressionFunctions.product(),
                        SpreadsheetExpressionFunctions.proper(),
                        SpreadsheetExpressionFunctions.quotient(),
                        SpreadsheetExpressionFunctions.radians(),
                        SpreadsheetExpressionFunctions.rand(),
                        SpreadsheetExpressionFunctions.randBetween(),
                        SpreadsheetExpressionFunctions.readLine(),
                        SpreadsheetExpressionFunctions.readStorage(),
                        SpreadsheetExpressionFunctions.readStorageText(),
                        SpreadsheetExpressionFunctions.removeEnv(),
                        SpreadsheetExpressionFunctions.removeSpreadsheetMetadataValue(),
                        SpreadsheetExpressionFunctions.replace(),
                        SpreadsheetExpressionFunctions.rept(),
                        SpreadsheetExpressionFunctions.right(),
                        SpreadsheetExpressionFunctions.roman(),
                        SpreadsheetExpressionFunctions.round(),
                        SpreadsheetExpressionFunctions.roundDown(),
                        SpreadsheetExpressionFunctions.roundUp(),
                        SpreadsheetExpressionFunctions.row(),
                        SpreadsheetExpressionFunctions.rows(),
                        SpreadsheetExpressionFunctions.runScript(),
                        SpreadsheetExpressionFunctions.saveSpreadsheetMetadata(),
                        SpreadsheetExpressionFunctions.search(),
                        SpreadsheetExpressionFunctions.second(),
                        SpreadsheetExpressionFunctions.setAlpha(),
                        SpreadsheetExpressionFunctions.setBlue(),
                        SpreadsheetExpressionFunctions.setCharset(),
                        SpreadsheetExpressionFunctions.setCurrency(),
                        SpreadsheetExpressionFunctions.setCurrentWorkingDirectory(),
                        SpreadsheetExpressionFunctions.setEnv(),
                        SpreadsheetExpressionFunctions.setGreen(),
                        SpreadsheetExpressionFunctions.setHomeDirectory(),
                        SpreadsheetExpressionFunctions.setHost(),
                        SpreadsheetExpressionFunctions.setIndentation(),
                        SpreadsheetExpressionFunctions.setLineEnding(),
                        SpreadsheetExpressionFunctions.setLocale(),
                        SpreadsheetExpressionFunctions.setRed(),
                        SpreadsheetExpressionFunctions.setSpreadsheetId(),
                        SpreadsheetExpressionFunctions.setSpreadsheetMetadataValue(),
                        SpreadsheetExpressionFunctions.setStyle(),
                        SpreadsheetExpressionFunctions.setText(),
                        SpreadsheetExpressionFunctions.setTimeOffset(),
                        SpreadsheetExpressionFunctions.setUser(),
                        SpreadsheetExpressionFunctions.shell(),
                        SpreadsheetExpressionFunctions.sign(),
                        SpreadsheetExpressionFunctions.sin(),
                        SpreadsheetExpressionFunctions.sinh(),
                        SpreadsheetExpressionFunctions.spreadsheetUrl(),
                        SpreadsheetExpressionFunctions.sqrt(),
                        SpreadsheetExpressionFunctions.style(),
                        SpreadsheetExpressionFunctions.styleGet(),
                        SpreadsheetExpressionFunctions.styleRemove(),
                        SpreadsheetExpressionFunctions.styleRemoveIf(),
                        SpreadsheetExpressionFunctions.styleReplaceIf(),
                        SpreadsheetExpressionFunctions.styleSet(),
                        SpreadsheetExpressionFunctions.styledText(),
                        SpreadsheetExpressionFunctions.substitute(),
                        SpreadsheetExpressionFunctions.sum(),
                        SpreadsheetExpressionFunctions.sumIf(),
                        SpreadsheetExpressionFunctions.switchFunction(),
                        SpreadsheetExpressionFunctions.t(),
                        SpreadsheetExpressionFunctions.tan(),
                        SpreadsheetExpressionFunctions.tanh(),
                        SpreadsheetExpressionFunctions.template(),
                        SpreadsheetExpressionFunctions.text(),
                        SpreadsheetExpressionFunctions.textJoin(),
                        SpreadsheetExpressionFunctions.textMatch(),
                        SpreadsheetExpressionFunctions.time(),
                        SpreadsheetExpressionFunctions.today(),
                        SpreadsheetExpressionFunctions.toGray(),
                        SpreadsheetExpressionFunctions.toHslColor(),
                        SpreadsheetExpressionFunctions.toHsvColor(),
                        SpreadsheetExpressionFunctions.toRgbColor(),
                        SpreadsheetExpressionFunctions.toRgbHexString(),
                        SpreadsheetExpressionFunctions.toWebColorName(),
                        SpreadsheetExpressionFunctions.treeText(),
                        SpreadsheetExpressionFunctions.trim(),
                        SpreadsheetExpressionFunctions.trueFunction(),
                        SpreadsheetExpressionFunctions.trunc(),
                        SpreadsheetExpressionFunctions.type(),
                        SpreadsheetExpressionFunctions.unichar(),
                        SpreadsheetExpressionFunctions.unicode(),
                        SpreadsheetExpressionFunctions.unmountStorage(),
                        SpreadsheetExpressionFunctions.upper(),
                        SpreadsheetExpressionFunctions.url(),
                        SpreadsheetExpressionFunctions.validationChoiceList(),
                        SpreadsheetExpressionFunctions.validationError(),
                        SpreadsheetExpressionFunctions.validationErrorIf(),
                        SpreadsheetExpressionFunctions.validationValue(),
                        SpreadsheetExpressionFunctions.value(),
                        SpreadsheetExpressionFunctions.valueType(),
                        SpreadsheetExpressionFunctions.weekDay(),
                        SpreadsheetExpressionFunctions.weekNum(),
                        SpreadsheetExpressionFunctions.writeStorage(),
                        SpreadsheetExpressionFunctions.writeStorageText(),
                        SpreadsheetExpressionFunctions.year(),
                        SpreadsheetExpressionFunctions.xor()
                    )
                )
            )
        );
    }

    @GwtIncompatible
    static Set<ExpressionFunction<?, SpreadsheetExpressionEvaluationContext>> nonGwtFunctions(final Set<ExpressionFunction<?, SpreadsheetExpressionEvaluationContext>> functions) {
        return Sets.immutable(functions)
            .concat(
                SpreadsheetExpressionFunctions.fileStorage()
            );
    }

    /**
     * Stop creation
     */
    private SpreadsheetExpressionFunctionProviders() {
        throw new UnsupportedOperationException();
    }
}
