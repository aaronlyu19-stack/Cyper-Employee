/**
 * 
 */
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.Session;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author gogogo
 *
 */
public interface SessionMapper {

	void saveSession(Session session);

	void saveOrUpdateSessionButNotUpdateSessionId(Session session);

	void deleteSession(Session session);

	void deleteSessionByUid(String uid);

	int updateSession(@Param("uid") String uid, @Param("appName") String appName, @Param("sessionId") String sessionId,
			@Param("timeout") int timeout);
	
	Session findSessionByUidAndAppName(@Param("uid") String uid, @Param("appName") String appName);

	List<Session> findSessionByUid(@Param("uid") String uid);

    int refreshSessionUpdateTime(@Param("uid") String uid, @Param("appName") String appName);

	Session getLatestSessionByUid(@Param("uid") String uid);

}
