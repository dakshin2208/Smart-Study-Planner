package com.studyplanner.config;

import com.studyplanner.model.Difficulty;
import com.studyplanner.model.SubjectType;
import com.studyplanner.model.Topic;
import com.studyplanner.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class InterviewDataInitializer implements CommandLineRunner {

    private final TopicRepository topicRepository;

    @Override
    public void run(String... args) {
        if (topicRepository.count() > 0) {
            return;
        }

        List<Topic> topics = new ArrayList<>();

        // DSA
        addTopic(topics, "Arrays & Hashing", Difficulty.EASY, SubjectType.DSA);
        addTopic(topics, "Two Pointers", Difficulty.EASY, SubjectType.DSA);
        addTopic(topics, "Sliding Window", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Stack", Difficulty.EASY, SubjectType.DSA);
        addTopic(topics, "Binary Search", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Linked List", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Trees (DFS/BFS)", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Tries", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Heap / Priority Queue", Difficulty.MEDIUM, SubjectType.DSA);
        addTopic(topics, "Backtracking", Difficulty.HARD, SubjectType.DSA);
        addTopic(topics, "Graphs (Dijkstra/Topological)", Difficulty.HARD, SubjectType.DSA);
        addTopic(topics, "Dynamic Programming", Difficulty.HARD, SubjectType.DSA);

        // DBMS
        addTopic(topics, "SQL Queries (Basics)", Difficulty.EASY, SubjectType.DBMS);
        addTopic(topics, "Normalization (1NF/2NF/3NF)", Difficulty.MEDIUM, SubjectType.DBMS);
        addTopic(topics, "ACID Properties", Difficulty.EASY, SubjectType.DBMS);
        addTopic(topics, "indexing and B-Trees", Difficulty.HARD, SubjectType.DBMS);
        addTopic(topics, "Transactions & Locks", Difficulty.MEDIUM, SubjectType.DBMS);
        addTopic(topics, "Joins and Subqueries", Difficulty.MEDIUM, SubjectType.DBMS);
        addTopic(topics, "NoSQL vs RDBMS", Difficulty.MEDIUM, SubjectType.DBMS);

        // Operating Systems
        addTopic(topics, "Process vs Threads", Difficulty.EASY, SubjectType.OS);
        addTopic(topics, "CPU Scheduling Algorithms", Difficulty.MEDIUM, SubjectType.OS);
        addTopic(topics, "Deadlock (Avoidance/Detection)", Difficulty.MEDIUM, SubjectType.OS);
        addTopic(topics, "Memory Management (Paging/Segmentation)", Difficulty.HARD, SubjectType.OS);
        addTopic(topics, "Virtual Memory", Difficulty.MEDIUM, SubjectType.OS);
        addTopic(topics, "System Calls", Difficulty.EASY, SubjectType.OS);

        // Computer Networks
        addTopic(topics, "OSI Model Layers", Difficulty.EASY, SubjectType.CN);
        addTopic(topics, "TCP vs UDP", Difficulty.EASY, SubjectType.CN);
        addTopic(topics, "HTTP/HTTPS & SSL/TLS", Difficulty.MEDIUM, SubjectType.CN);
        addTopic(topics, "DNS and IP Addressing", Difficulty.MEDIUM, SubjectType.CN);
        addTopic(topics, "Routing Protocols", Difficulty.HARD, SubjectType.CN);
        addTopic(topics, "Load Balancing", Difficulty.MEDIUM, SubjectType.CN);

        // System Design
        addTopic(topics, "Scalability (Vertical vs Horizontal)", Difficulty.EASY, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "Consistent Hashing", Difficulty.MEDIUM, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "Microservices vs Monolith", Difficulty.MEDIUM, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "Caching (Redis/Memcached)", Difficulty.MEDIUM, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "Database Sharding", Difficulty.HARD, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "Message Queues (Kafka/RabbitMQ)", Difficulty.HARD, SubjectType.SYSTEM_DESIGN);
        addTopic(topics, "CAP Theorem", Difficulty.MEDIUM, SubjectType.SYSTEM_DESIGN);

        topicRepository.saveAll(topics);
    }

    private void addTopic(List<Topic> list, String name, Difficulty diff, SubjectType type) {
        Topic topic = new Topic();
        topic.setName(name);
        topic.setDifficulty(diff);
        topic.setSubjectType(type);
        list.add(topic);
    }
}
