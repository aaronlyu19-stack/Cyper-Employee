package cn.caijiajia.loancore.component.gateway.standingbook;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Setter
@Getter
public class ExtraPlanData implements Serializable {

	private static final long serialVersionUID = 1L;

	private String amount;

	private String tagType;

	private LocalDateTime tagTime;

	private JSONObject tagContent;

	private String adjustId;

}
