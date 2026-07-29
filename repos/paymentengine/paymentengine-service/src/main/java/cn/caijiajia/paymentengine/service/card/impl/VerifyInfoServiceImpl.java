package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyExtInfo;
import cn.caijiajia.paymentengine.repository.dto.TVerifyInfo;
import cn.caijiajia.paymentengine.repository.dto.TVerifyInfoExample;
import cn.caijiajia.paymentengine.repository.master.TVerifyInfoMapper;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/03 10:41
 */
@Service
@Slf4j
public class VerifyInfoServiceImpl implements IVerifyInfoService {


    @Autowired
    private TVerifyInfoMapper verifyInfoMapper;
    @Autowired
    private ModelMapper modelMapper;



    @Override
    public boolean insert(VerifyInfo verifyInfo) {
        Args.notNull(verifyInfo, "verifyInfo");
        TVerifyInfo record = new TVerifyInfo();
        modelMapper.map(verifyInfo, record);
        if(StringUtils.isBlank(record.getVerifySerial())){
            record.setTransSerial(IDUtils.genUUID());
        }
        record.setExtInfo(JSON.toJSONString(verifyInfo.fetchExtInfo()));
        record.setEdition(1);
        int count = verifyInfoMapper.insertSelective(record);
        return count > 0;
    }

    @Override
    public VerifyInfo getByVerifySerial(String verifySerial) {
        TVerifyInfo tVerifyInfo = getTVerifyInfoByVerifySerial(verifySerial);
        if (tVerifyInfo == null) {
            return null;
        }
        return convertVerifyInfo(tVerifyInfo);
    }

    private VerifyInfo convertVerifyInfo(TVerifyInfo tVerifyInfo) {
        VerifyInfo verifyInfo = new VerifyInfo();
        modelMapper.map(tVerifyInfo, verifyInfo);
        if(StringUtils.isNotBlank(tVerifyInfo.getExtInfo())){
            verifyInfo.setExtInfo(JSON.parseObject(tVerifyInfo.getExtInfo(), VerifyExtInfo.class));
        }
        return verifyInfo;
    }

    private TVerifyInfo getTVerifyInfoByVerifySerial(String verifySerial) {
        TVerifyInfoExample example = new TVerifyInfoExample();
        example.createCriteria().andVerifySerialEqualTo(verifySerial);
        List<TVerifyInfo> tVerifyInfoList = verifyInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tVerifyInfoList)) {
            return null;
        }
        return tVerifyInfoList.get(0);
    }

    @Override
    public boolean updateByVerifySerial(VerifyInfo verifyInfo) {
        Args.notNull(verifyInfo, "verifyInfo");
        TVerifyInfo tVerifyInfoSource = getTVerifyInfoByVerifySerial(verifyInfo.getVerifySerial());
        if (tVerifyInfoSource == null) {
            return false;
        }
        Integer edition = tVerifyInfoSource.getEdition();
        TVerifyInfoExample example = new TVerifyInfoExample();
        example.createCriteria().andVerifySerialEqualTo(verifyInfo.getVerifySerial());
        TVerifyInfo record = new TVerifyInfo();
        modelMapper.map(verifyInfo, record);
        record.setEdition(edition);
        if(verifyInfo.getExtInfo() != null){
            record.setExtInfo(JSON.toJSONString(verifyInfo.fetchExtInfo()));
        }
        record.setVerifySerial(null);
        int count = verifyInfoMapper.updateByExampleSelective(record,example);
        return count > 0;
    }

    @Override
    public VerifyInfo getByTransSerial(String transSerial) {
        TVerifyInfoExample example = new TVerifyInfoExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        List<TVerifyInfo> tVerifyInfoList = verifyInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tVerifyInfoList)) {
            return null;
        }
        return convertVerifyInfo(tVerifyInfoList.get(0));
    }

    @Override
    public VerifyInfo getByUidAndVerifyToken(String uid, String channelSerial) {
        TVerifyInfoExample example = new TVerifyInfoExample();
        example.createCriteria().andUidEqualTo(uid).andVerifyTokenEqualTo(channelSerial);
        List<TVerifyInfo> tVerifyInfoList = verifyInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tVerifyInfoList)) {
            return null;
        }
        return convertVerifyInfo(tVerifyInfoList.get(0));
    }


}

