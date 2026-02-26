package com.tao.night.blog.controller.vo;

/**
 * Created by Taohaowei on 2017/7/28.
 * 控制页码VO
 */
public class PageVO {

    private static final int DEFAULT_PAGE_WINDOW = 9;
    private static final int PAGE_WINDOW_OFFSET = 4;

    private int nowPage = 1;
    private int listSize;
    private int pageCount;
    private int pageSize;

    public PageVO() {
    }

    public PageVO(int nowPage, int listSize, int pageSize) {
        this.nowPage = nowPage;
        this.listSize = listSize;
        setPageSize(pageSize);
    }

    private void recalculate() {
        this.pageCount = (listSize + pageSize - 1) / pageSize;
    }

    public int getNowPage() {
        return nowPage;
    }

    public void setNowPage(int nowPage) {
        if (nowPage > pageCount && pageCount != 0) {
            this.nowPage = pageCount;
        } else if (nowPage < 1) {
            this.nowPage = 1;
        } else {
            this.nowPage = nowPage;
        }
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public int getListSize() {
        return listSize;
    }

    public void setListSize(int listSize) {
        this.listSize = listSize;
    }

    public int getBegin() {
        return (nowPage - 1) * pageSize;
    }

    public int getEnd() {
        int end = getBegin() + pageSize;
        return Math.min(end, listSize);
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
        recalculate();
    }

    public int getBeginPage() {
        return Math.max(nowPage - PAGE_WINDOW_OFFSET, 1);
    }

    public int getEndPage() {
        return Math.min(getBeginPage() + DEFAULT_PAGE_WINDOW, pageCount);
    }

    @Override
    public String toString() {
        return "PageVO{" +
                "nowPage=" + nowPage +
                ", listSize=" + listSize +
                ", pageCount=" + pageCount +
                ", pageSize=" + pageSize +
                ", begin=" + getBegin() +
                ", end=" + getEnd() +
                '}';
    }
}
