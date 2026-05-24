package com.example.util;

/**
 * 設定関連の専用エラー。
 * これにより Main 側で「設定を直してね！」とユーザーに伝えやすくなります。
 */
public class ConfigException extends RuntimeException {
    public ConfigException(String message) {
        super(message);
    }
    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}