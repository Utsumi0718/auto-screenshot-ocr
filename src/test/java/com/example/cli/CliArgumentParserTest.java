package com.example.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.awt.Rectangle;
import static org.junit.jupiter.api.Assertions.*;

public class CliArgumentParserTest {
    private final CliArgumentParser parser = new CliArgumentParser();

    // --- テスト用の共通定数 ---
    private static final String VALID_TITLE = "Title";
    private static final int VALID_PAGE_COUNT = 10;
    private static final String VALID_KEY = "SPACE";
    private static final String VALID_EMAIL = "test@example.com";
    private static final String VALID_FOLDER = "1GRlABOXOXblyPDsCqSq09mUg5MPFMjdz";

    // テスト用のダミーRectangle
    private static final Rectangle DUMMY_RECT = new Rectangle(0, 0, 1920, 1080);

    private static final String KEY_SPACE = "SPACE";
    private static final String KEY_RIGHT = "RIGHT";
    private static final String KEY_LEFT = "LEFT";

    @Nested
    @DisplayName("Parserの構造テスト：配列からの切り出し検証")
    class ParserTests {
        @Test
        @DisplayName("正常系：5つの正しい引数が渡された場合、解析が成功し全画面Rectが設定されること")
        void shouldParseArguments() {
            String[] args = {VALID_TITLE, String.valueOf(VALID_PAGE_COUNT), VALID_KEY, VALID_EMAIL, VALID_FOLDER};

            CliArguments cli = parser.parse(args);

            assertAll("解析結果のチェック",
                    () -> assertEquals(VALID_TITLE, cli.title()),
                    () -> assertEquals(VALID_PAGE_COUNT, cli.pageCount()),
                    () -> assertEquals(VALID_KEY, cli.nextPageKey()),
                    () -> assertEquals(VALID_EMAIL, cli.shareEmail()),
                    () -> assertEquals(VALID_FOLDER, cli.folderId()),
                    // Parser内部でRectangleが生成されているか確認
                    () -> assertNotNull(cli.toRectangle())
            );
        }

        @Test
        @DisplayName("異常系：引数の数が足りない場合、エラーが発生すること")
        void shouldThrowExceptionWhenArgsAreMissing() {
            String[] insufficientArgs = {VALID_TITLE, "10"};
            assertThrows(IllegalArgumentException.class, () -> parser.parse(insufficientArgs));
        }
    }

    @Nested
    @DisplayName("CliArgumentsの入力ルール検証：データが正しい形式か")
    class RuleTests {
        @Test
        @DisplayName("異常系：タイトルが空または空白の場合、エラーが発生すること")
        void shouldThrowExceptionWhenTitleIsInvalid() {
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments("", VALID_PAGE_COUNT, VALID_KEY, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments("  ", VALID_PAGE_COUNT, VALID_KEY, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
        }

        @Test
        @DisplayName("異常系：ページ数が0またはマイナスの場合、エラーが発生すること")
        void shouldThrowExceptionWhenPageCountIsInvalid() {
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments(VALID_TITLE, 0, VALID_KEY, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments(VALID_TITLE, -1, VALID_KEY, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
        }

        @Test
        @DisplayName("正常系：許可された操作キーが受理されること")
        void shouldAcceptValidNextPageKeys() {
            assertDoesNotThrow(() -> new CliArguments(VALID_TITLE, VALID_PAGE_COUNT, KEY_RIGHT, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
            assertDoesNotThrow(() -> new CliArguments(VALID_TITLE, VALID_PAGE_COUNT, KEY_LEFT, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
            assertDoesNotThrow(() -> new CliArguments(VALID_TITLE, VALID_PAGE_COUNT, KEY_SPACE, VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
        }

        @Test
        @DisplayName("異常系：許可されていない操作キーの場合、エラーが発生すること")
        void shouldThrowExceptionWhenNextPageKeyIsInvalid() {
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments(VALID_TITLE, VALID_PAGE_COUNT, "ENTER", VALID_EMAIL, VALID_FOLDER, DUMMY_RECT));
        }

        @Test
        @DisplayName("異常系：フォルダIDの形式が不当な場合、エラーが発生すること")
        void shouldThrowExceptionWhenFolderIdIsInvalidFormat() {
            assertThrows(IllegalArgumentException.class,
                    () -> new CliArguments(VALID_TITLE, VALID_PAGE_COUNT, VALID_KEY, VALID_EMAIL, "short-id", DUMMY_RECT));
        }
    }
}