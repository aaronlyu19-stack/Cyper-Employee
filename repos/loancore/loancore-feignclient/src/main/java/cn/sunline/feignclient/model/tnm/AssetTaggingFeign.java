package cn.sunline.feignclient.model.tnm;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 资产打标列表
 * @author gaomeiling
 *
 */
public class AssetTaggingFeign extends ReqInfo{
	
	private static final long serialVersionUID = 1L;
	/**
	 * 期供ID
	 */
	@NotBlank(message="期供ID不能为空")
	@JsonProperty
	private String termId;
	/**
	 * 标签种类
	 */
	@NotBlank(message="标签种类不能为空")
	@JsonProperty
	private TagKind tagKind;
	/**
	 * 标签类型
	 */
	@NotBlank(message="标签类型不能为空")
	@JsonProperty
	private String tagType;
	/**
	 * 打标时间
	 */
	@NotNull(message="打标时间不能为空")
	@JsonProperty
	private Date tagTime;
	/**
	 * 标签内容
	 */
	@JsonProperty
	private String tagContent;
	
	public String getTermId() {
		return termId;
	}
	public void setTermId(String termId) {
		this.termId = termId;
	}
	public String getTagType() {
		return tagType;
	}
	public void setTagType(String tagType) {
		this.tagType = tagType;
	}
	public String getTagContent() {
		return tagContent;
	}
	public void setTagContent(String tagContent) {
		this.tagContent = tagContent;
	}
	public Date getTagTime() {
		return tagTime;
	}
	public void setTagTime(Date tagTime) {
		this.tagTime = tagTime;
	}
	public TagKind getTagKind() {
		return tagKind;
	}
	public void setTagKind(TagKind tagKind) {
		this.tagKind = tagKind;
	}

	
}
