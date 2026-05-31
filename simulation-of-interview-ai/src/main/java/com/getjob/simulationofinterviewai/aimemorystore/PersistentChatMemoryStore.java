package com.getjob.simulationofinterviewai.aimemorystore;

import com.getjob.simulationofinterviewai.entity.ChatMessages;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public class PersistentChatMemoryStore implements ChatMemoryStore {
        @Autowired
        private MongoTemplate mongoTemplate;

        @Override
        public List<ChatMessage> getMessages(Object memoryId) {
                Criteria criteria = Criteria.where("memoryId").is(memoryId);
                Query query = new Query(criteria);
                ChatMessages one = mongoTemplate.findOne(query, ChatMessages.class);
                if (one == null){
                        return new ArrayList<>();
                }

                return ChatMessageDeserializer.messagesFromJson(one.getContent());

        }

        @Override
        public void updateMessages(Object memoryId, List<ChatMessage> messages) {

                Criteria criteria = Criteria.where("memoryId").is(memoryId);
                Query query = new Query(criteria);

                Update update = new Update();
                update.set("content", ChatMessageSerializer.messagesToJson(messages));

                //根据query条件能查询出文档，则修改文档；否则新增文档
                mongoTemplate.upsert(query, update, ChatMessages.class);
        }

        @Override
        public void deleteMessages(Object memoryId) {
                Criteria criteria = Criteria.where("memoryId").is(memoryId);
                Query query = new Query(criteria);
                mongoTemplate.remove(query, ChatMessages.class);
        }
    }