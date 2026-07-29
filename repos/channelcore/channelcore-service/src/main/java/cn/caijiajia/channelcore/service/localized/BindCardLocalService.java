package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BindCardLocalService extends BaseLocalService<BindCardWrapMapper, BindCard> {

   public BindCard getCardBySerial(String channel,String cuid,String serial){
        return baseMapper.getCardBySerial(channel,cuid,serial);
   }

   public List<BindCard> findAllByBankCnAndChannelDESC(String channel,String bankCardNo){
	   return baseMapper.findAllByBankCnAndChannelDESC(channel, bankCardNo);
   }
   
   public List<BindCard> findAllByBankCnAndChannelAndSerialOrderByUpDesc(String channel,String bankCardNo,String serial){
	   return baseMapper.findAllByBankCnAndChannelAndSerialOrderByUpDesc(channel, bankCardNo, serial);
   }
}