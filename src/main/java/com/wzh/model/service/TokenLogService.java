package com.wzh.model.service;

import cn.hutool.core.util.ObjUtil;
import com.mongodb.client.result.UpdateResult;
import com.wzh.model.model.TokenLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

/**
 * @author wzh
 */
@Slf4j
public class TokenLogService {

    private final MongoTemplate mongoTemplate;

    public TokenLogService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public TokenLog recordTokenLog(TokenLog tokenLog){
        if (ObjUtil.isNull(tokenLog)){
            return null;
        }
        TokenLog save = mongoTemplate.save(tokenLog);
        return save;
    }

    public boolean updateTokenLog(TokenLog tokenLog,Update update){
        if (ObjUtil.isNull(tokenLog)){
            return false;
        }
        UpdateResult updateResult = mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(tokenLog.getId())),
                update,
                TokenLog.class
        );

        return updateResult.getModifiedCount()==1;
    }
}
