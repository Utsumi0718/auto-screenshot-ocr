package com.example.drive;

import java.io.File;
import java.io.IOException;

/**
 [クラスの役割]
 * - DriveClient インターフェースを実装した、開発・テスト用の「擬似（モック）クラス」です。
 * - ネットワーク通信や Google 認証を一切行わず、すべてのリクエストに対して
 * - 「成功したフリ」をします。
 * - これにより、Google API の制限や通信環境に左右されず、メインロジックの動作確認に
 * - 集中することが可能になります。
 */

public class MockDriveClient implements DriveClient {

  /**
   * ファイルをアップロードした「ことにする」メソッドです。
   * 実際には Google Drive には送信せず、即座にダミーの ID を返します。
   * * @param file 送信対象（実際には読み込まれません）
   * @param mimeType ファイル形式
   * @return 固定の文字列 "mock-file-id"
   */
  @Override
  public String uploadFile(File file, String mimeType) throws IOException {
    // 画面上に「今、テスト中ですよ」とわかるようにログを出すと親切です
    System.out.println("[MOCK] ファイルをアップロードしたことにしました: " + file.getName());

    return "mock-file-id";
  }

  /**
   * ファイル共有をした「ことにする」メソッドです。
   * 実際には何もせず、エラーも発生させずに終了します。
   * * @param fileId 共有対象の ID
   * @param email 共有相手のメールアドレス
   */
  @Override
  public void shareFile(String fileId, String email) throws IOException {
    // 共有のフリだけして終了
    System.out.println("[MOCK] ファイルを共有したことにしました: " + email);
  }
}
