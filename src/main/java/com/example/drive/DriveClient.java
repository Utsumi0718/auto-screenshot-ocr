package com.example.drive;

import java.io.File;
import java.io.IOException;

/**
 [インターフェースの役割]
 * - Google Drive に対して「どんな操作ができるか」という共通の窓口（契約）を定義します。
 * - 本物の Drive API を使う DriveService と、テスト用の MockDriveClient の両方が
 * - このルールに従うことで、プログラムの他の部分を書き換えることなく
 * -「本物」と「偽物」を自由に入れ替えられるようになります。
 */

public interface DriveClient {

  /**
   * 指定されたファイルを Google Drive の指定フォルダへアップロードします。
   * * @param file アップロードしたいローカルの物理ファイル
   * @param mimeType ファイルの種類（例: "application/pdf"）
   * @return アップロード完了後に Google Drive 側で割り振られた一意のファイルID
   * @throws IOException ネットワークエラーや権限不足で失敗した場合
   */
  String uploadFile(File file, String mimeType) throws IOException;

  /**
   * アップロード済みのファイルを、特定のメールアドレスを持つユーザーへ共有します。
   * * @param fileId 共有したいファイルの ID
   * @param email 共有相手のメールアドレス
   * @throws IOException 通信エラーや指定したユーザーが見つからない場合に発生
   */
  void shareFile(String fileId, String email) throws IOException;
}