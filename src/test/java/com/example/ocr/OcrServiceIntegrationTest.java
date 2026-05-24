package com.example.ocr;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import java.io.File;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import net.sourceforge.tess4j.Tesseract;

/**
 * [テストクラスの役割]
 * - 「画像読み込み → 白黒加工 → OCR解析 → HOCR出力」という
 * - 新しくなった OcrService の内部パイプラインが正しく繋がっているかを検証します。
 */
@Tag("integration")
class OcrServiceIntegrationTest {

  // --- 定数の定義 ---
  private static final String TESS_DATA_ROOT = "tessdata";
  private static final String IMAGE_DIR      = "src/test/resources/test_images";
  private static final String OUTPUT_PATH    = "target/test-output/full-ocr-result.html";

  @Test
  @DisplayName("統合テスト：画像加工（白黒化）を経て、正しく HOCR データが抽出・保存できること")
  void shouldFullProcessAndExtractHocr(){

    // --- ① [準備] ---
    // 警告解消：出力先のクリーンアップとディレクトリ作成（戻り値を検証）
    prepareOutputDirectory();

    OcrInitializer initializer = new OcrInitializer();
    Tesseract tesseract = initializer.initializeOcr(TESS_DATA_ROOT);
    OcrService service = new OcrService(tesseract);

    // --- ② [実行] ---
    // 警告解消：長いメソッドからリスト取得ロジックを分離可能ですが、ここでは可読性のために整理
    List<File> images = fetchImageFiles();

    StringBuilder sb = new StringBuilder();
    for (File img : images) {
      // 内部的に「読み込み」「白黒加工」「解析」を実行
      String hocr = service.extractHocr(img);
      sb.append(hocr).append("\n");
    }

    new TextFileWriter().writeToFile(sb.toString(), OUTPUT_PATH);

    // --- ③ [検証] ---
    File outputFile = new File(OUTPUT_PATH);
    assertTrue(outputFile.exists(), "結果ファイルが出力されていません");

    String result = sb.toString();
    assertTrue(result.contains("class='ocr_page'"), "HOCRのページ構造が含まれていません");
    assertTrue(result.contains("bbox"), "座標情報(bbox)が含まれていません");

    System.out.println("OCR Integration Test Passed. Output: " + OUTPUT_PATH);
  }

  /**
   * 警告解消のための抽出メソッド：出力先ディレクトリを安全に準備します
   */
  private void prepareOutputDirectory() {
    File file = new File(OUTPUT_PATH);
    if (file.exists()) {
      boolean deleted = file.delete();
      assertTrue(deleted, "既存のテスト出力ファイルの削除に失敗しました");
    }
    File parent = file.getParentFile();
    if (parent != null && !parent.exists()) {
      boolean created = parent.mkdirs();
      assertTrue(created, "出力ディレクトリの作成に失敗しました");
    }
  }

  /**
   * 警告解消のための抽出メソッド：画像ファイルリストを取得し、存在を検証します
   */
  private List<File> fetchImageFiles() {
    List<File> images = new ImageFileFinder().findImages(IMAGE_DIR);
    assertFalse(images.isEmpty(), "テスト用の画像が見つかりません: " + IMAGE_DIR);
    return images;
  }
}
