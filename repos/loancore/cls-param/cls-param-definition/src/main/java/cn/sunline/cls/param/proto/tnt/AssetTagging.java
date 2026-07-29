package cn.sunline.cls.param.proto.tnt;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 资产打标列表
 * @author gaomeiling
 *
 */
@ApiModel("资产打标列表请求对象")
public class AssetTagging extends ReqInfo{
	
	private static final long serialVersionUID = 1L;
	/**
	 * 期供ID
	 */
	@ApiModelProperty(value = "期供ID")
	@NotBlank(message="期供ID不能为空")
	@JsonProperty
	private String termId;
	/**
	 * 标签种类
	 */
	@ApiModelProperty(value = "标签种类 P|过程标 H|处置标")
	@NotNull(message="标签种类不能为空")
	@JsonProperty
	private TagKind tagKind;
	/**
	 * 标签类型
	 */
	@ApiModelProperty(value = "标签类型 PRE_SOLD|待出让 LITIGATION|诉讼中 ADJUDICATED|已判决 PRE_ABS|ABS预打标 SOLD|出让 ABS|ABS ABS_REVERT|ABS撤销")
	@NotBlank(message="标签类型不能为空")
	@JsonProperty
	private String tagType;
	/**
	 * 打标时间
	 */
	@ApiModelProperty(value = "打标时间")
	@NotNull(message="打标时间不能为空")
	@JsonProperty
	private Date tagTime;
	/**
	 * 标签内容
	 */
	@ApiModelProperty(value = "标签内容，json字符串")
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
