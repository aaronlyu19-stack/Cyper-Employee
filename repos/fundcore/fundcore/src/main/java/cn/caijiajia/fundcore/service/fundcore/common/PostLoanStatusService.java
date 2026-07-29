package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.PostLoanStatus;
import cn.caijiajia.fundcore.domain.PostLoanStatusExample;
import cn.caijiajia.fundcore.mapper.PostLoanStatusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 目前只有新网用，公共库暂时不用改
 * Created by zhanghao on 2019/8/28.
 */
@Service
public class PostLoanStatusService {

    @Autowired
    private PostLoanStatusMapper postLoanStatusMapper;

    public PostLoanStatusExample createUsablePostLoanByDate(Date date) {
        PostLoanStatusExample postLoanStatusExample = new PostLoanStatusExample();
        postLoanStatusExample.createCriteria().andReportDateEqualTo(date).andFlagEqualTo(true);
        return postLoanStatusExample;
    }

    public Integer countUsablePostLoanByDate(Date date) {
        PostLoanStatusExample postLoanStatusExample = createUsablePostLoanByDate(date);
        return postLoanStatusMapper.countByExample(postLoanStatusExample);
    }

    public List<PostLoanStatus> getUsablePostLoanByLimit(Date date, Integer begin, Integer limit) {
        PostLoanStatusExample postLoanStatusExample = setLimitQuery(createUsablePostLoanByDate(date), begin, limit);
        return postLoanStatusMapper.selectByExample(postLoanStatusExample);
    }

    public PostLoanStatusExample setLimitQuery(PostLoanStatusExample postLoanStatusExample, Integer begin, Integer limit) {
        postLoanStatusExample.setOrderByClause("created_at limit " + begin + "," + limit);
        return postLoanStatusExample;
    }

    public void updatePostLoanStatusToUsable(Date date) {
        PostLoanStatus updatePostLoan = new PostLoanStatus();
        updatePostLoan.setFlag(false);
        postLoanStatusMapper.updateByExampleSelective(updatePostLoan, createUsablePostLoanByDate(date));
    }
}
