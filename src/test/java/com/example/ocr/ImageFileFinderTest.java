package com.example.ocr;

import org.junit.jupiter.api.DisplayName;  // テスト結果に表示する「分かりやすい名前」を設定する
import org.junit.jupiter.api.Test; // JUnit 5 の @Test アノテーションをインポート
import java.io.File; // File クラスをインポート
import java.util.List; // List インターフェースをインポート
import static org.junit.jupiter.api.Assertions.*; // アサーションメソッドを静的インポート

/**
 * [テストクラスの役割]
 * - 画像ファイルの抽出ロジック、および「ページ順（ファイル名順）」の並び替えが
 * - 正しく行われるかを厳格にチェックします。
 */
class ImageFileFinderTest {

  // --- 定数の定義（数字やパスに名前を付けて分かりやすくする） ---
  private static final int MINIMUM_IMAGE_COUNT = 2; // 並び順を比較するために最低限必要な枚数
  private static final int FIRST_INDEX = 0;         // リストの先頭
  private static final int SECOND_INDEX = 1;        // リストの2番目
  private static final String TEST_RESOURCE_PATH = "src/test/resources/test_images";
  private static final String EMPTY_DIR_PATH = "src/test/resources/empty_dir";
  private static final String NON_EXISTENT_PATH = "not_exist_path_999";

  @Test
  @DisplayName("正常系：画像が含まれるディレクトリから、名前順（昇順）でリストが取得できること")
  void shouldFindImageFilesInAlphabeticalOrder() {
    // [準備] テスト対象の生成
    ImageFileFinder finder = new ImageFileFinder();
    // ※ TEST_RESOURCE_PATH 内に image_001.png, image_002.png がある前提

    // [実行] 画像ファイルを探し出す（冗長な変数 testDir を削除し、定数を直接使用）
    List<File> images = finder.findImages(TEST_RESOURCE_PATH);

    // [検証] リストが空でなく、正しくファイルが見つかっていることを確認
    assertNotNull(images, "結果のリスト自体が null になってはいけません");
    assertTrue(images.size() >= MINIMUM_IMAGE_COUNT, "テストには最低2枚の画像が必要です");


    // 【重要】ソート順の検証
    // リストの0番目が、1番目よりも名前順で「前」であることを確認
    String firstFileName = images.get(FIRST_INDEX).getName();
    String secondFileName = images.get(SECOND_INDEX).getName();

    assertTrue(firstFileName.compareTo(secondFileName) < 0,
            "ファイルが名前順でソートされていません: " + firstFileName + " vs " + secondFileName);
  }

  @Test
  @DisplayName("異常系：存在しないディレクトリを指定した場合、IllegalArgumentException が発生すること")
  void shouldThrowExceptionWhenDirectoryDoesNotExist() {
    // [準備]
    ImageFileFinder finder = new ImageFileFinder();

    // [実行＆検証] 存在しないパスを指定した際、即座にエラーを投げることを確認
    assertThrows(IllegalArgumentException.class,
            () -> finder.findImages(NON_EXISTENT_PATH),
            "存在しないディレクトリを指定した場合は、適切な例外を投げるべきです"
    );
  }

  @Test
  @DisplayName("境界値テスト：空のディレクトリを指定した場合、エラーにならずに空のリストが返ってくること")
  void shouldReturnEmptyListWhenDirectoryIsEmpty() {
    // [準備] テスト対象の生成
    ImageFileFinder finder = new ImageFileFinder();

    // フォルダが存在しない場合は作成しておく（戻り値を無視せず、安全に作成・確認する）
    File emptyDirFile = new File(EMPTY_DIR_PATH);
    if (!emptyDirFile.exists()) {
      boolean created = emptyDirFile.mkdirs();
      assertTrue(created || emptyDirFile.exists(), "テスト用の空ディレクトリの作成に失敗しました");
    }

    // [検証] エラーにならず、「見つかりませんでした（空リスト）」と返ってくるのが正しい振る舞い
    // 冗長な変数 emptyDir を削除し、定数を直接使用
    List<File> images = finder.findImages(EMPTY_DIR_PATH);
    assertTrue(images.isEmpty(), "空のディレクトリからは空のリストが返るべきです");
  }
}
