package com.example.util;
import org.junit.jupiter.api.DisplayName;  // テスト結果に表示する「分かりやすい名前」を設定する
import org.junit.jupiter.api.Test;             // このメソッドが「テストケース」であることを宣言する
import java.io.FileOutputStream;       // ファイルにバイナリデータを書き込むためのクラス
import java.io.File;                          // 作成や操作の対象となるファイルを指し示すためのクラス
import java.io.IOException;               // ファイルの書き込み失敗などの例外を扱うためのクラス
import static org.junit.jupiter.api.Assertions.*; // 実行結果（ファイルが作成されたか等）を判定するためのメソッド群

/**
 [テストクラスの役割]
 * - 一時的な作業ディレクトリやファイルの削除（クリーンアップ）機能を検証します。
 * - ファイルが正常に消せる場合はもちろん、「ファイルがロックされている」「そもそもフォルダがない」
 * - といったイレギュラーな状況下でも、プログラムが安全に動作することを確認します。
 */
class TempFileManagerTest {

  /**
   * OS（主にWindows）によるファイル削除の反映遅延を考慮し、わずかに待機します。
   */
  private void waitBriefly() {
    try {
      Thread.sleep(100);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Test
  @DisplayName("正常系：指定したディレクトリとその中身のファイルが全て削除されること")
  void cleanup_deletesFilesAndDirectory() throws IOException {
    // --- ① [変数と初期値の設定] ---
    // 他のテストと重複しないよう、実行時刻を名前に含めたユニークなディレクトリを作成
    String uniqueName = "test-temp-dir-" + System.currentTimeMillis();
    File tempDir = new File(uniqueName);

    assertTrue(tempDir.mkdir(), "テスト用ディレクトリが作成できませんでした");

    File tempFile1 = new File(tempDir, "test1.txt");
    File tempFile2 = new File(tempDir, "test2.txt");

    // テスト用のダミーファイルを作成
    assertTrue(tempFile1.createNewFile(), "test1.txt が作成できませんでした");
    assertTrue(tempFile2.createNewFile(), "test2.txt が作成できませんでした");

    // --- ② [実行順序と処理] ---
    // クリーンアップ処理を実行
    TempFileManager.cleanup(tempDir.getPath());
    waitBriefly();

    // --- ③ [最終的な出力のまとめ（検証）] ---
    assertFalse(tempFile1.exists(), "ファイル1が削除されていること");
    assertFalse(tempFile2.exists(), "ファイル2が削除されていること");
    assertFalse(tempDir.exists(), "親ディレクトリ自体も削除されていること");
  }

  @Test
  @DisplayName("境界値：存在しないディレクトリを指定しても、例外が発生せずに安全に終了すること")
  void cleanup_doesNotThrow_whenDirectoryDoesNotExist() {
    // [準備] 確実に存在しないディレクトリ名
    String nonExistentDir = "test-temp-dir-does-not-exist-12345";

    // [実行＆検証] 何も起きない（エラーにならない）ことが正しい振る舞い
    assertDoesNotThrow(() -> TempFileManager.cleanup(nonExistentDir),
            "存在しないディレクトリを指定しても例外を投げないこと");
  }

  @Test
  @DisplayName("異常系：ファイルがロックされて削除できない場合でも、プログラムがクラッシュしないこと")
  void cleanup_continues_whenFileCannotBeDeleted() throws IOException {
    // --- ① [変数と初期値] ---
    File tempDir = new File("test-temp-dir-locked");

    if (tempDir.exists()) {
      TempFileManager.cleanup(tempDir.getPath());
      waitBriefly();
    }
    assertTrue(tempDir.mkdir(), "テスト用ディレクトリが作成できませんでした");

    File lockedFile = new File(tempDir, "locked.txt");
    assertTrue(lockedFile.createNewFile(), "検証用ファイルが作成できませんでした");

    // --- ② [特殊な動作：ファイルロックのシミュレート] ---
    // ファイルを書き込みモードで開いたまま（ロック状態）にして、削除を試みる
    try (FileOutputStream fos = new FileOutputStream(lockedFile)) {

      // この状態で cleanup を実行
      TempFileManager.cleanup(tempDir.getPath());
      waitBriefly();

      // --- ③ [検証] ---
      // ロックされているため削除は失敗するはずだが、プログラムが停止していないことを確認
      assertTrue(lockedFile.exists(), "ロックされたファイルは削除されずに残っていること");
      assertTrue(tempDir.exists(), "ファイルが残っているため、ディレクトリも残っていること");
    }

    // --- ④ [後処理] ---
    // ロックを解除（try-with-resourcesを抜ける）した後に改めて掃除
    TempFileManager.cleanup(tempDir.getPath());
  }
}