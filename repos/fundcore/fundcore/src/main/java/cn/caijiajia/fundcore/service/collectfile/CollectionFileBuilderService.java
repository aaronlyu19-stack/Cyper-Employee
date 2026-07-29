package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Primary
public class CollectionFileBuilderService implements ICollectionFileBuilderService {
    private Map<String, ICollectionFileBuilderService> ICollectionFileBuilderMap = Maps.newHashMap();

    //TODO:checkstyle
    @Autowired
    private void init(List<ICollectionFileBuilderService> ICollectionFileBuilderList) {
        ICollectionFileBuilderList.stream().filter(value -> value != this).forEach(this::map);
    }

    public String builderV2(LendTransBo lendTransBo, JSONObject extraParam,List<SubFileTransferReq> list){
        if(list==null){
          throw new IllegalArgumentException("传入参数不能为空");
        }
        try{
            ERROR_MSG.remove();
            List <SubFileTransferReq> builder = builder(lendTransBo, extraParam);
            if(CollectionUtils.isEmpty(builder)|| StringUtils.isNotBlank(ERROR_MSG.get())){
                return ERROR_MSG.get();
            };
            if(CollectionUtils.isNotEmpty(builder)){
                list.addAll(builder);
            }
            return null;
        }finally {
            ERROR_MSG.remove();

        }

    }

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {
        if (ICollectionFileBuilderMap.containsKey(lendTransBo.getBank())) {
            return ICollectionFileBuilderMap.get(lendTransBo.getBank()).builder(lendTransBo, extraParam);
        }
        return null;
    }

    private void map(ICollectionFileBuilderService iCollectionFileBuilderService) {
        String simpleName = iCollectionFileBuilderService.getClass().getSimpleName();
        simpleName = simpleName.substring(0, 1).toLowerCase() + simpleName.substring(1);
        for (BankEnum bankEnum : BankEnum.values()) {
            //如果是BankEnum
            String bankName = bankEnum.toString().toLowerCase() + "CollectionFileBuilderService";
            if (bankName.equals(simpleName)) {
                if (ICollectionFileBuilderMap.containsKey(bankEnum.toString())) {
                    //如果存在则抛出异常不允许存在两个
                    throw new CjjClientException(1001, "不允许多个相同银行的服务器新=" + simpleName + "老=" + ICollectionFileBuilderMap.get(bankEnum.toString()).getClass().getSimpleName());
                } else {
                    ICollectionFileBuilderMap.put(bankEnum.toString(), iCollectionFileBuilderService);
                    return;
                }
            }
        }
        throw new CjjClientException(1001, "命名ICollectionFileBuilderService的不符合规则=" + simpleName);
    }

    @Override
    public Map<String, Object> getFileName(LendTransBo lendTransBo, JSONObject jsonObject) {
        if (ICollectionFileBuilderMap.containsKey(lendTransBo.getBank())) {
            return ICollectionFileBuilderMap.get(lendTransBo.getBank()).getFileName(lendTransBo, jsonObject);
        }
        return null;
    }
}
