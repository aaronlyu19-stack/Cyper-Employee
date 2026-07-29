package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GeneraCommonInfoPushQuery implements CommonInfoPushQueryService {
    private List<CommonInfoPushQueryServiceHelper> helpers;

    @Autowired
    public void init(List<CommonInfoPushQueryService> commonInfoPushQueryServiceList){
        helpers=commonInfoPushQueryServiceList.stream().map(this::helper).collect(Collectors.toList());
    }

    @Override
    public CommonPushInfoResult process(CommonInfoPushBo commonInfoPushBo, CommonPushInfoResult commonPushInfoResult) {
        Boolean hasResult=false;
        if(commonPushInfoResult!=null){
            hasResult=true;
        }
        for (CommonInfoPushQueryServiceHelper helper : helpers) {
            if(helper.bo.isInstance(commonInfoPushBo)){
                if(!hasResult){
                    return helper.service.process(commonInfoPushBo);
                }else {
                   if(helper.result.isInstance(commonPushInfoResult)){
                       return helper.service.process(commonInfoPushBo,commonPushInfoResult);
                   }
                }
            }
        }
        throw new CjjServerException(1001,"确实处理通用信息查询的process");
    }
    private  class CommonInfoPushQueryServiceHelper{
        private ResolvableType bo;
        private ResolvableType result;
        private CommonInfoPushQueryService service;

        public CommonInfoPushQueryServiceHelper(ResolvableType bo,ResolvableType result,CommonInfoPushQueryService service){
            this.bo=bo;
            this.result=result;
            this.service=service;
        }

    }

    protected CommonInfoPushQueryServiceHelper helper(CommonInfoPushQueryService commonInfoPushQueryService){
        ResolvableType[] generics = ResolvableType.forType(commonInfoPushQueryService.getClass()).as(CommonInfoPushQueryService.class).getGenerics();
        return new CommonInfoPushQueryServiceHelper(generics[0],generics[1],commonInfoPushQueryService);
    }



}
