package com.example.drive;

import com.google.api.client.http.FileContent;       // ローカルファイルを「送信用データ」にパッケージングするクラス
import com.google.api.services.drive.Drive;          // Google Drive の操作（アップロード等）全般を担当する司令塔
import com.google.api.services.drive.model.Permission; // 「誰が」「何ができるか」という共有設定を定義するクラス
import java.io.File;                                 // PC上の「物理的なファイル」を指し示すクラス
import java.io.IOException;                          // 通信失敗などの入出力エラーをキャッチするためのクラス

import java.util.Collections; //【ツール】権限リストなどを簡単に作成するための補助ツール

/**
 [クラスの役割]
 * - DriveClient インターフェースを実装し、Google Drive API を使用して
 * - 実際のファイル操作（アップロード・共有）を行う「現場責任者」です。
 * - DriveAuthService から受け取った通行証を使い、安全な通信路を確立して
 * - クラウド上でのファイル管理を完遂します。
 */

public class DriveService implements DriveClient {

  private final Drive drive;  // Google Drive API を操作するための心臓部（サービスオブジェクト）
  private final String folderId; // ファイルを保存する先のフォルダID（Google Drive上の住所）

  /**
   * [テスト用コンストラクタ]
   * 外部からモック（偽物）の Drive オブジェクトを注入することで、
   * ネットワーク通信を発生させずにテストを行うために使用します。
   */
  public DriveService(Drive drive, String folderId) {
    this.drive = drive;
    this.folderId = folderId;
  }

  /**
   * [メインコンストラクタ]
   * 認証を行い、Google Drive と通信するための準備を整えます。
   * @param folderId アップロード先となる Google Drive のフォルダID
   */
  public DriveService(String folderId) throws Exception {
    this.folderId = folderId;

    // 認証サービスを呼び出し、ユーザーの許可（通行証）を得る
    DriveAuthService authService = new DriveAuthService();

    // Google Drive サービスを組み立てる（ビルド）
    this.drive = new Drive.Builder(
            com.google.api.client.googleapis.javanet.GoogleNetHttpTransport.newTrustedTransport(),
            com.google.api.client.json.jackson2.JacksonFactory.getDefaultInstance(),
            authService.authorize() // ここでブラウザが立ち上がり認証が行われる
    )
            .setApplicationName("Auto Screenshot OCR Tool") // Google側に通知するアプリ名
            .build();
  }

  /**
   * 物理ファイルを Google Drive にアップロードします。
   */
  @Override
  public String uploadFile(File file, String mimeType) throws IOException {
    try {
      // 1. Google Drive 上での「名前」や「場所」といった情報を設定
      com.google.api.services.drive.model.File metadata =
              new com.google.api.services.drive.model.File();
      metadata.setName(file.getName()); // ファイル名
      metadata.setParents(Collections.singletonList(this.folderId)); // 保存先フォルダ

      // 2. 実際のファイルの中身（コンテンツ）を準備
      FileContent content = new FileContent(mimeType, file);

      // 3. 実行：Google Drive サーバーへ送信
      com.google.api.services.drive.model.File uploadedFile =
              drive.files().create(metadata, content).execute();

      // アップロードに成功したら、そのファイル固有の ID を返却する
      return uploadedFile.getId();

    } catch (IOException e) {
      // 失敗した場合は、どのファイルでこけたのかを添えて例外を投げる
      throw new IOException("ファイルのアップロードに失敗しました: " + file.getName(), e);
    }
  }

  /**
   * 指定したファイルに対して、特定のユーザーに「閲覧権限」を付与します。
   */
  @Override
  public void shareFile(String fileId, String email) throws IOException {
    try {
      // 1. どんな権限を与えるかの定義（Permission）を作成
      Permission permission = new Permission();
      permission.setType("user");      // 「特定のユーザー」に対して
      permission.setRole("reader");    // 「閲覧のみ」の権限を
      permission.setEmailAddress(email); // 「このメールアドレス」の人に付与

      // 2. 実行：Google Drive サーバーの共有設定を更新
      drive.permissions().create(fileId, permission).execute();

    } catch (IOException e) {
      // 失敗した場合は、対象の ID とメールアドレスをログに残すために例外を投げる
      throw new IOException("ファイル共有に失敗しました: fileId=" + fileId + ", email=" + email, e);
    }
  }
}