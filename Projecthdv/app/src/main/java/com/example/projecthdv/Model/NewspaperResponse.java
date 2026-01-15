package com.example.projecthdv.Model;

import java.util.List;

public class NewspaperResponse {
    private String code;
    private String message;
    private NewspaperData data;

    // Các phương thức getter và setter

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

    public NewspaperData getData() {
        return data;
    }

    public void setData(NewspaperData data) {
        this.data = data;
    }

    // Lớp dữ liệu báo
    public static class NewspaperData {
        private List<Newspaper> content;
        private int pageNumber;
        private int pageSize;
        private int totalPages;
        private int totalElements;
        private boolean lastPage;

        // Các phương thức getter và setter

        public List<Newspaper> getContent() {
            return content;
        }

        public void setContent(List<Newspaper> content) {
            this.content = content;
        }

        public int getPageNumber() {
            return pageNumber;
        }

        public void setPageNumber(int pageNumber) {
            this.pageNumber = pageNumber;
        }

        public int getPageSize() {
            return pageSize;
        }

        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(int totalElements) {
            this.totalElements = totalElements;
        }

        public boolean isLastPage() {
            return lastPage;
        }

        public void setLastPage(boolean lastPage) {
            this.lastPage = lastPage;
        }
    }
}
