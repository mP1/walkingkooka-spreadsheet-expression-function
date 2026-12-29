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
import walkingkooka.Cast;
import walkingkooka.collect.list.Lists;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.spreadsheet.expression.FakeSpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.meta.HasSpreadsheetIdTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;

import java.util.Objects;
import java.util.Optional;

public final class SpreadsheetExpressionFunctionSetSpreadsheetIdTest extends SpreadsheetExpressionFunctionTestCase<SpreadsheetExpressionFunctionSetSpreadsheetId, Void>
    implements HasSpreadsheetIdTesting {

    @Test
    public void testApplyWithoutSpreadsheetId() {
        final SpreadsheetExpressionEvaluationContext context = this.createContext();

        this.applyAndCheck2(
            this.createBiFunction(),
            Lists.empty(),
            context,
            null
        );

        this.spreadsheetIdAndCheck(
            context
        );
    }

    @Test
    public void testApplyWithSpreadsheetId() {
        final SpreadsheetExpressionEvaluationContext context = this.createContext();

        this.applyAndCheck2(
            this.createBiFunction(),
            Lists.of(SPREADSHEET_ID),
            context,
            null
        );

        this.spreadsheetIdAndCheck(
            context,
            SPREADSHEET_ID
        );
    }

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createBiFunction(),
            "setSpreadsheetId"
        );
    }

    @Override
    public SpreadsheetExpressionFunctionSetSpreadsheetId createBiFunction() {
        return SpreadsheetExpressionFunctionSetSpreadsheetId.INSTANCE;
    }

    @Override
    public int minimumParameterCount() {
        return 0;
    }

    @Override
    public SpreadsheetExpressionEvaluationContext createContext() {
        return new FakeSpreadsheetExpressionEvaluationContext() {

            @Override
            public <T> Optional<T> environmentValue(final EnvironmentValueName<T> environmentValueName) {
                return SPREADSHEET_ID.equals(environmentValueName) ?
                    Cast.to(
                        this.spreadsheetId()
                    ) :
                    Optional.empty();
            }

            @Override
            public Optional<SpreadsheetId> spreadsheetId() {
                return this.spreadsheetId;
            }

            @Override
            public void setSpreadsheetId(final Optional<SpreadsheetId> spreadsheetId) {
                Objects.requireNonNull(spreadsheetId, "spreadsheetId");
                this.spreadsheetId = spreadsheetId;
            }

            private Optional<SpreadsheetId> spreadsheetId = NO_SPREADSHEET_ID;
        };
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetExpressionFunctionSetSpreadsheetId> type() {
        return SpreadsheetExpressionFunctionSetSpreadsheetId.class;
    }
}
