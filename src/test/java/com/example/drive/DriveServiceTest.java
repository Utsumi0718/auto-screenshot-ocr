package com.example.drive;

import org.junit.jupiter.api.DisplayName;  // テスト結果に表示する「分かりやすい名前」を設定する
import org.junit.jupiter.api.Test;         // このメソッドが「テストケース」であることを宣言する
import java.io.File;                      // ファイルやディレクトリを操作するためのクラス
import java.io.IOException;               // 入出力エラーをキャッチして処理するためのクラス
import static org.junit.jupiter.api.Assertions.*; // 実行結果が正しいか判定（比較）するためのメソッド群

/**
 [テストクラスの役割]
 * - Google Drive 操作の「身代わり（Mock）」が、正しく機能するかを検証します。
 * - 本物の DriveService をテストするにはインターネット接続や認証が必要ですが、
 * - このテストはそれらがなくても「プログラムの論理構造」が正しいことを証明します。
 */

class DriveServiceTest {

  @Test
  @DisplayName("Mock動作確認：ファイルをアップロードした際に、あらかじめ決められた固定IDが返ってくること")
  void mockDriveClient_ShouldReturnStaticId() throws IOException {
    // ① [変数と初期値の設定]
    // 本物ではなく「影武者」を生成。テスト用のダミーファイル情報を用意します。
    DriveClient client = new MockDriveClient();
    File dummyFile = new File("dummy.pdf");
    String mimeType = "application/pdf";

    // ② [実行順序と処理]
    // 実際にアップロードメソッドを呼び出します。
    String fileId = client.uploadFile(dummyFile, mimeType);

    // ③ [特殊な動作]
    // MockDriveClient は内部で通信を行わず、常に "mock-file-id" を返す契約になっています。

    // ④ [最終的な出力のまとめ]
    // 戻ってきた ID が期待値と一致するかを検証します。
    assertEquals("mock-file-id", fileId, "Mockは固定のIDを返すべきです");
  }

  @Test
  @DisplayName("Mock動作確認：ファイル共有を呼び出した際に、例外が発生せずに正常終了すること")
  void mockDriveClient_ShareFile_ShouldNotThrowException() {
    // ① [変数と初期値]
    // 共有テスト用のダミーデータを用意します。
    DriveClient client = new MockDriveClient();
    String fileId = "test-id";
    String email = "test@example.com";

    // ② & ③ [実行と特殊動作]
    // Mock の共有処理は何もしない（＝エラーが起きない）ことが正解です。
    // assertDoesNotThrow は「例外が投げられないこと」を合格条件にします。
    assertDoesNotThrow(() -> client.shareFile(fileId, email),
            "Mockの共有処理で例外が発生してはいけません");
  }
}