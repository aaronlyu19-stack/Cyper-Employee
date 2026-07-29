package cn.caijiajia.channelcore.service.bo.file;

import com.alibaba.fastjson.annotation.JSONField;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ImagewareBO {
	/** 影像路径 **/
	private String filePath;
	/** 影像存储桶 **/
	private String bucketName;
	/** 文件base64 **/
	// 注意：
	@JSONField(serialize = false)
	private String imgBase64;
	/** 文件名 **/
	private String fileName;
}
