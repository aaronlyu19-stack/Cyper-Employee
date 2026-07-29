package cn.sunline.cls.own.service.feign;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;

public interface TNMCutDayForAcct {

	CutDayResponse tryCutDay(@PathVariable("pId") String arg0, @RequestBody CutDayRequest arg1);

	CutDayResponse confirmCutDay(@PathVariable("cutDayDate") String arg0, @PathVariable("pId") String arg1);

	CutDayResponse cancelCutDay(@PathVariable("pId") String arg0, @RequestBody CutDayRequest arg1);

}
