package com.example.util;

import java.util.Properties;
import java.io.IOException;
import java.io.InputStream;

public class ConfigLoader {

  private static final String DEFAULT_CONFIG = "application.properties";
  private static final String KEY_TESSDATA_PATH = "tessdata.path";

  /**
   * 設定ファイルを読み込み、Configレコードを生成して返します。
   */
  public static Config load() {
    // 【修正】ただの文字列ではなく、ファイルを読み込むメソッドを呼び出すように変更
    return load(DEFAULT_CONFIG);
  }

  /**
   * 指定されたファイル名から設定を読み込みます。
   * 【修正】上の static メソッドから呼べるように、ここにも static を追加
   */
  public static Config load(String fileName){
    Properties props = new Properties();

    // 【修正】static メソッド内では getClass() が使えないため、ConfigLoader.class に変更
    try(InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(fileName)){

      if(input == null){
        throw new ConfigException("設定ファイルが見つかりません: " + fileName);
      }
      props.load(input);
    } catch (IOException e){
      throw new ConfigException("設定ファイルの読み込み中にエラーが発生しました: " + fileName, e);
    }

    // ファイルの中から "tessdata.path" の値を取り出す
    String path = props.getProperty(KEY_TESSDATA_PATH);

    // 【追加】もしファイルの中にキーが無かった場合の安全対策
    if (path == null || path.trim().isEmpty()) {
      throw new ConfigException(KEY_TESSDATA_PATH + " が設定されていません: " + fileName);
    }

    try{
      return new Config(path);
    } catch (IllegalArgumentException e){
      throw new ConfigException("設定値が不正です: " + fileName, e);
    }
  }
}