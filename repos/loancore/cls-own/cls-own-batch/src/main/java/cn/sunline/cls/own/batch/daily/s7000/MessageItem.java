package cn.sunline.cls.own.batch.daily.s7000;

import java.util.List;

public class MessageItem {

	private List<CutMessageItem> cutMessageItem;

	private List<CutMessageItem> apiCutMessageItem;

	public List<CutMessageItem> getCutMessageItem() {
		return cutMessageItem;
	}

	public void setCutMessageItem(List<CutMessageItem> cutMessageItem) {
		this.cutMessageItem = cutMessageItem;
	}

	public List<CutMessageItem> getApiCutMessageItem() {
		return apiCutMessageItem;
	}

	public void setApiCutMessageItem(List<CutMessageItem> apiCutMessageItem) {
		this.apiCutMessageItem = apiCutMessageItem;
	}
}
