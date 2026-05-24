package com.example.cli; // このクラスが「cli（コマンドライン・インターフェース）」グループに属することを示します。

import java.awt.Toolkit;   // OSの情報を取得するためのツール（画面サイズ取得に使用）
import java.awt.Dimension; // 幅と高さのセットを保持するクラス
import java.awt.Rectangle; // 座標(x,y)とサイズ(w,h)をまとめて保持するクラス

/**
 * [クラスの役割]
 * 起動時に渡された「文字列の配列」を解析し、バリデーション（妥当性確認）を行った上で
 * システム専用のデータ保持クラス（CliArguments）を生成するパーサー（解析器）です。
 */
public class CliArgumentParser {

    // --- ① 変数や初期値の設定（定数定義） ---
    // 引数配列の何番目に何のデータが入っているかを名前で定義し、読み間違いを防ぎます。
    private static final int IDX_TITLE = 0;  // 0番目：タイトル
    private static final int IDX_PAGES = 1;  // 1番目：ページ数
    private static final int IDX_KEY = 2;    // 2番目：操作キー
    private static final int IDX_EMAIL = 3;  // 3番目：メールアドレス
    private static final int IDX_FOLDER = 4; // 4番目：フォルダID

    // 動作に必要な最低限の引数の数
    private static final int REQUIRED_COUNT = 5;

    /**
     * コマンドライン引数を解析し、CliArguments オブジェクトを返します。
     * @param args コマンドラインから渡された文字列配列
     */
    public CliArguments parse(String[] args) {

        // --- ② 実行順に沿った処理（バリデーションと変換） ---

        // 1. 引数の数が足りているかチェック（足りなければここで即終了）
        validateArgCount(args);

        // 2. ページ数（文字列）を数値（int）に変換
        //    "10" という文字を計算可能な 10 という数値に変える処理です。
        int pageCount = parsePageCount(args[IDX_PAGES]);

        // --- ③ 特殊な動作（自動的な環境情報の取得） ---

        // ユーザーが座標を指定しなくてもいいように、プログラム側で気を利かせる処理です。
        // Toolkit を使って、今このプログラムが動いている PC の「画面全体のサイズ」を取得します。
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        // 取得したサイズを元に、「左上(0,0)から画面いっぱい」という四角形（Rectangle）を作成します。
        Rectangle fullScreenRect = new Rectangle(0, 0, screen.width, screen.height);

        // --- ④ 最終的な出力の決定 ---

        // 全ての材料（タイトル、数値化したページ数、自動取得した画面サイズなど）を揃えて
        // CliArguments という「完成されたデータセット」を作成して呼び出し元（Main）に返します。
        return new CliArguments(
                args[IDX_TITLE],
                pageCount,
                args[IDX_KEY],
                args[IDX_EMAIL],
                args[IDX_FOLDER],
                fullScreenRect
        );
    }

    /**
     * 引数の個数が不足していないか検証する内部メソッドです。
     */
    private void validateArgCount(String[] args) {
        if (args.length < REQUIRED_COUNT) {
            // 足りない場合は、使い方のヒント（Usage）を添えてエラーを投げます。
            throw new IllegalArgumentException("引数が足りません。Usage: <title> <pages> <key> <email> <folderId>");
        }
    }

    /**
     * ページ数を数値に変換する内部メソッドです。
     */
    private int parsePageCount(String pageCountStr) {
        try {
            // 文字列を整数に変換。もし "abc" などが渡されたら catch 側へ飛びます。
            return Integer.parseInt(pageCountStr);
        } catch (NumberFormatException e) {
            // エラーの内容を「数値で指定してください」と分かりやすく書き換えて報告します。
            throw new IllegalArgumentException("ページ数は数値で指定してください: " + pageCountStr);
        }
    }
}