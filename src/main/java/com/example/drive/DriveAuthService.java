package com.example.drive;

import com.google.api.client.auth.oauth2.Credential; // 最終的な通行証（トークン）を保持するクラス
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp; // デスクトップアプリとして認証を実行する「監督」役
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver; // ブラウザの「許可」をローカルで自動受信する「窓口」役
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow; // 認可コードをトークンに換える「メインロジック」
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets; // Google Cloudから取得した「身分証(JSON)」を扱うクラス
import com.google.api.client.http.javanet.NetHttpTransport; // Googleと通信を行うための「HTTP通信エンジン」
import com.google.api.client.json.jackson2.JacksonFactory; // やり取りするJSONデータを解析・変換する「翻訳者」
import com.google.api.services.drive.DriveScopes; // Google Driveの「どの権限」を要求するかを定義するクラス

import java.io.InputStream;           // ファイルなどのデータを「入力ストリーム」として扱うクラス
import java.io.InputStreamReader;     // バイト流を文字流に変換して読み込むためのクラス
import java.nio.file.Files;           // ファイルのコピー、移動、読み取りなどの便利な操作を行うクラス
import java.nio.file.Path;            // ファイルやディレクトリのパス（所在）を表現するクラス
import java.util.Collections;         // リストのソートや「要素1つだけのリスト」作成などに使うクラス

/**
 [クラスの役割]
 * - Google Drive API を利用するための「OAuth 2.0 認証」を一手に引き受けるクラスです。
 * - 初回実行時にはブラウザを立ち上げてユーザーに許可を求め、取得した「通行証（トークン）」を
 * - ローカル PC に保存します。次回以降はその保存された通行証を使い、ログインなしで
 * - 自動アップロードを実現します。
 */

public class DriveAuthService {

    // Google Cloud Console で作成し、ダウンロードした「身分証ファイル」の置き場所
    private static final String CREDENTIALS_PATH = "credentials/google-drive-oauth.json";

    // 一度取得した「通行証（トークン）」を保管しておく隠しフォルダ（ユーザーホーム直下）
    private static final Path TOKEN_DIR = Path.of(System.getProperty("user.home"), ".auto-screenshot-ocr");

    /**
     * 認証フローを実行し、API操作に必要な Credential（認証情報）を取得します。
     */
    public Credential authorize() throws Exception {

        // 1. プログラム内部（リソース）から「身分証 JSON」を読み込む
        InputStream in = getClass().getClassLoader().getResourceAsStream(CREDENTIALS_PATH);
        if (in == null) {
            throw new IllegalStateException("OAuth JSON が見つかりません: " + CREDENTIALS_PATH);
        }

        // 2. JSONファイルの中身を Java のオブジェクトに変換（パース）
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
                JacksonFactory.getDefaultInstance(),
                new InputStreamReader(in)
        );

        // 3. 通行証（トークン）を保存するためのフォルダがなければ作成
        Files.createDirectories(TOKEN_DIR);

        // 4. 認証の「手順（フロー）」を構築する
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                new NetHttpTransport(),                // 通信用のエンジン
                JacksonFactory.getDefaultInstance(),  // JSON解析用のツール
                clientSecrets,                        // アプリ自体の身分証
                Collections.singleton(DriveScopes.DRIVE) // 「ファイル操作だけ」という限定的な権限を要求
        )
                .setAccessType("offline") // アプリが動いていない時もトークンを更新できるように設定
                .setDataStoreFactory(new com.google.api.client.util.store.FileDataStoreFactory(TOKEN_DIR.toFile())) // トークンの保存先を指定
                .build();

        // 5. ブラウザから「許可したよ！」という通知を受け取るための、一時的な待機窓口（ポート8888）を用意
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();

        // 6. ブラウザを起動してユーザーに許可を求め、最終的な「通行証（Credential）」を返却
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }
}