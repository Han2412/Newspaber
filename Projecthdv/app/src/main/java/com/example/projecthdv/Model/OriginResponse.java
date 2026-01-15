package com.example.projecthdv.Model;

import java.util.List;

public class OriginResponse {
    private String code;
    private String message;
    private List<Origin> data; // Đổi tên từ 'origins' thành 'data' để khớp với JSON

    // Getter và Setter
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Origin> getData() {
        return data;
    }

    public void setData(List<Origin> data) {
        this.data = data;
    }
}
