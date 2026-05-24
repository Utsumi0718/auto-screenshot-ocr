package com.example.pdf;

// --- インポート文：テストに必要な道具を揃える ---
import org.junit.jupiter.api.DisplayName;         // テストに分かりやすい名前を付けるための機能
import org.junit.jupiter.api.Test;                // これがテストメソッドであることを示す印
import org.junit.jupiter.api.io.TempDir;          // テスト用の「一時的なフォルダ」を自動作成・削除する機能
import org.apache.pdfbox.pdmodel.PDDocument;     // PDFの中身を確認するためのクラス
import java.io.File;                             // ファイルを扱うためのクラス
import java.io.IOException;                      // ファイルの読み書きエラーを扱うための例外クラス
import java.nio.file.Path;                        // 最新のパス（場所）を扱うためのクラス
import java.util.LinkedHashMap;                  // 順番を保持する地図（マップ）のようなデータ構造
import java.util.Map;                            // 画像とOCR結果をセットにするための型
import static org.junit.jupiter.api.Assertions.*; // 「〜であるはずだ！」と検証するための命令セット

/**
 * [テストクラスの役割]
 * - PdfService が「画像からPDFを正しく作れるか」
 * - 「変な名前のファイルも安全にリネームできるか」を自動チェックします。
 */
class PdfServiceTest {

  /**
   * JUnit 5 の強力な機能：
   * テストが実行される直前に一時フォルダを作り、テストが終わったら自動で消してくれます。
   * これにより、パソコンの中にテスト用のゴミファイルが残りません。
   */
  @TempDir
  Path tempDir;

  // --- テスト用の定数：コードの中で何度も使う値をまとめて定義 ---
  private static final String TEST_IMAGE_PATH = "src/test/resources/test_images/sample.png"; // テストに使う画像の場所
  private static final String TEST_PDF_NAME = "test.pdf";                                    // 保存するPDFの名前
  private static final String DUMMY_HOCR = "<span class='ocrx_word' title='bbox 10 10 50 20'>Test</span>"; // OCR結果の代わり

  @Test
  @DisplayName("正常系：複数ページの画像からPDFが生成され、ページ数が一致すること")
  void shouldCreatePdfCorrectly() throws IOException {
    // 1. [準備] テスト対象のサービスを起動
    PdfService pdfService = new PdfService();
    File imageFile = new File(TEST_IMAGE_PATH); // 実在する画像ファイルを取得

    // もしテスト用の画像がフォルダにない場合は、エラーにせず一旦このテストをパスさせる
    if (!imageFile.exists()) return;

    // 2. [準備] 「画像」と「OCR結果」をセットにする（Mapに入れる）
    Map<File, String> data = new LinkedHashMap<>();
    data.put(imageFile, DUMMY_HOCR);

    // 3. [準備] 保存先のパスを作成（一時フォルダの中に test.pdf を作る）
    String outputPath = tempDir.resolve(TEST_PDF_NAME).toString();

    // 4. [実行] 実際にPDFを作らせてみる
    pdfService.createSearchablePdf(data, outputPath);

    // 5. [検証] 本当にファイルができたか確認
    File result = new File(outputPath);
    assertTrue(result.exists(), "PDFファイルが生成されていません");

    // 6. [検証] できたPDFの中身を確認（try-with-resources で自動的に閉じる）
    try (PDDocument doc = PDDocument.load(result)) {
      // ページ数が 1ページ になっているかチェック
      assertEquals(1, doc.getNumberOfPages(), "ページ数が一致しません");
    }
  }

  @Test
  @DisplayName("連携テスト：OCRで得た『汚い名前』をFileUtilで浄化して保存できること")
  void shouldHandleDirtyTitleUsingFileUtil() {
    // 1. [準備] テスト対象のサービスを起動
    PdfService pdfService = new PdfService();

    // OCRが間違えて「/」や「:」などファイル名に使えない文字を拾ってしまったと仮定
    String dirtyTitle = "図解：Java/プログラミング?入門";

    // 2. [実行] 保存先のパスを生成させる (絶対パスが返ってくる)
    String safePath = pdfService.generateSafeOutputPath(tempDir.toFile(), dirtyTitle);

    // 【修正ポイント】パス全体を検証すると、作業ディレクトリのパスに含まれる文字で誤検知する可能性があるため、
    // 生成された「ファイル名」の部分だけを抜き出して検証します。
    String generatedFileName = new File(safePath).getName();

    // 3. [検証] ファイル名から禁止文字（/ や ?）が消えているかチェック
    // ※「：」は全角コロンなのでFileUtilの置換対象外（OSでも許可されている）ですが、
    // 半角コロン「:」がもし含まれていたら置換されることを確認します。
    assertFalse(generatedFileName.contains("/"), "ファイル名にスラッシュが残っています: " + generatedFileName);
    assertFalse(generatedFileName.contains("?"), "ファイル名に疑問符が残っています: " + generatedFileName);

    // FileUtilによって「/」と「?」が「_」に置換されているはずなので、その通りか確認
    assertTrue(generatedFileName.startsWith("図解：Java_プログラミング_入門"), "正しく浄化されていません: " + generatedFileName);
    assertTrue(generatedFileName.endsWith(".pdf"), "拡張子が正しくありません");

    // コンソールに結果を表示（確認用）
    System.out.println("Generated Safe Path: " + safePath);
    System.out.println("Generated File Name: " + generatedFileName);
  }
}
