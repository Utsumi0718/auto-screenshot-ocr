package com.example.cli; // このクラスが「cli（コマンドライン・インターフェース）」グループに属することを示します。

import java.awt.Rectangle; // 撮影範囲（座標とサイズ）を一つの塊として扱うためのクラスをインポートします。

/**
 * [クラスの役割]
 * コマンドラインから入力された実行パラメーター（タイトル、ページ数など）を
 * ひとまとめにして安全に持ち運ぶための「不変（値が変わらない）」のデータコンテナです。
 * record を使用することで、getterメソッドなどを書かなくても自動で生成されます。
 */
public record CliArguments(
        String title,          // 撮影した本のタイトル（保存時のフォルダ名やファイル名に使われます）
        int pageCount,         // ループを回す総ページ数（数値として保持されます）
        String nextPageKey,    // 次のページへ進むためのキー（"RIGHT", "SPACE" など）
        String shareEmail,     // 完成したPDFを自動共有する相手のメールアドレス
        String folderId,       // Google ドライブ上の保存先フォルダを一意に識別するID
        Rectangle captureArea  // ★自動計算された、撮影すべき画面の範囲（全画面）
) {
    // --- ① 変数や初期値の設定（定数定義） ---
    // バリデーション（値の妥当性チェック）で比較に使うための「基準値」を定義します。
    private static final int PAGE_VARIATION = 0; // ページ数は0より大きくなければならない、という基準。

    // GoogleドライブのフォルダIDとして正しい形式（英数字、ハイフン、アンダースコアで25文字以上）かを判定するための「型紙」。
    private static final String FOLDER_ID_PATTERN = "^[a-zA-Z0-9_-]{25,}$";

    /**
     * コンパクトコンストラクタ
     * この record が new された瞬間に、中身のデータが「正しいか」を厳格に検査します。
     * 引数リスト (String title, ...) を書かなくて良いのが record の特徴です。
     */
    public CliArguments {

        // --- ② 実行順に沿った処理（入力値のチェック） ---

        // 1. タイトルのチェック：何も書かれていない（null）か、中身が空っぽ（空白）ならエラー。
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("タイトルは必須入力です。");
        }

        // 2. ページ数のチェック：0以下（マイナスなど）が指定されたら、撮影できないのでエラー。
        if (pageCount <= PAGE_VARIATION) {
            throw new IllegalArgumentException("ページ数は1以上で指定してください。");
        }

        // 3. 操作キーのチェック：プログラムが対応している "RIGHT", "LEFT", "SPACE" 以外ならエラー。
        //    ※"ENTER"などはまだ教えていないので、ここで弾きます。
        if (!"RIGHT".equals(nextPageKey) && !"LEFT".equals(nextPageKey) && !"SPACE".equals(nextPageKey)) {
            throw new IllegalArgumentException("操作キーが無効です。");
        }

        // 4. フォルダIDのチェック：Googleドライブのルール（英数字など）に合っていない変な文字列ならエラー。
        if (folderId == null || !folderId.matches(FOLDER_ID_PATTERN)) {
            throw new IllegalArgumentException("不正なフォルダID形式です。");
        }

        // 5. メールのチェック：最低限「@」が入っているか。入っていなければアドレスとして不完全なのでエラー。
        if (shareEmail == null || !shareEmail.contains("@")) {
            throw new IllegalArgumentException("有効なメールアドレスを入力してください。");
        }
    }

    /**
     * 保持している全画面範囲（Rectangle）を取得するためのメソッド。
     * Main.java 側で「どこを撮るか」を決める際に、このメソッドを呼び出して情報を引き出します。
     * * @return 撮影範囲の四角形オブジェクト
     */
    public Rectangle toRectangle() {
        // --- ③ 特殊な動作（戻り値の決定） ---
        // フィールドに保存されている captureArea（全画面サイズ）をそのまま返します。
        return captureArea;
    }
}