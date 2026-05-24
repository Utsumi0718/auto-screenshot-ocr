package com.example.drive;

/**
 [クラスの役割]
 * - DriveClient インターフェースを実装したクラスのインスタンスを生成する「工場（Factory）」です。
 * - 実行時の設定（フラグ）一つで、本物の Google Drive サーバーに接続するか、
 * - あるいはテスト用のモックに差し替えるかを一元管理します。
 * - これにより、利用側（Main）は具体的なクラス名を意識せずに済みます。
 */


public class DriveClientFactory {
  /**
   * 指定された条件に基づいて、最適な DriveClient を生成して返却します。
   *
   * @param folderId Google Drive 上の保存先フォルダID
   * @param useMock  true の場合、通信を行わない MockDriveClient を生成します
   * @return 状況に応じた DriveClient のインスタンス
   * @throws Exception DriveService の初期化（認証など）で問題が発生した場合
   */
  public static DriveClient create(String folderId, boolean useMock) throws Exception {

    // 1. テストモード（useMock が true）の判定
    if (useMock) {
      // 本物には繋がず、開発効率を優先して「影武者」を派遣する
      return new MockDriveClient();
    }

    // 2. 通常モード（本番稼働）
    // 指定されたフォルダIDを持って、本物の「現場責任者」を派遣する
    return new DriveService(folderId);
  }
}