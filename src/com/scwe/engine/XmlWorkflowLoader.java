package com.scwe.engine;

import com.scwe.demo.SimpleTask;
import com.scwe.model.Task;
import com.scwe.model.TaskPriority;
import com.scwe.rules.DependencyRule;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlWorkflowLoader {

    public List<Task> loadWorkflow(String xmlFilePath) throws Exception {
        File xmlFile = new File(xmlFilePath);
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(xmlFile);

        doc.getDocumentElement().normalize();

        NodeList taskNodes = doc.getElementsByTagName("task");
        Map<String, Task> idToTaskMap = new HashMap<>();
        List<Task> tasks = new ArrayList<>();
        Map<String, List<String>> pendingDependencies = new HashMap<>();

        for (int i = 0; i < taskNodes.getLength(); i++) {
            Node node = taskNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                String id = element.getAttribute("id");
                String name = element.getAttribute("name");
                int duration = Integer.parseInt(element.getAttribute("duration"));
                String priorityStr = element.getAttribute("priority");
                TaskPriority priority = TaskPriority.valueOf(priorityStr.toUpperCase());

                // For demo purposes, we assume all XML tasks are SimpleTask
                SimpleTask task = new SimpleTask(name, duration, priority);
                // We overwrite the random ID with the one from XML to make dependency mapping
                // easier?
                // Actually Task generates a random ID. Let's keep a mapping of "XML ID" to
                // "Real Task Object".

                idToTaskMap.put(id, task);
                tasks.add(task);

                // Check dependencies
                NodeList depNodes = element.getElementsByTagName("dependency");
                if (depNodes.getLength() > 0) {
                    List<String> deps = new ArrayList<>();
                    for (int j = 0; j < depNodes.getLength(); j++) {
                        deps.add(depNodes.item(j).getTextContent());
                    }
                    pendingDependencies.put(id, deps);
                }
            }
        }

        // Second pass: Link dependencies
        for (Map.Entry<String, List<String>> entry : pendingDependencies.entrySet()) {
            String taskId = entry.getKey();
            List<String> dependencyIds = entry.getValue();

            Task currentTask = idToTaskMap.get(taskId);
            List<String> realDependencyIds = new ArrayList<>();

            for (String depXmlId : dependencyIds) {
                Task depTask = idToTaskMap.get(depXmlId);
                if (depTask != null) {
                    realDependencyIds.add(depTask.getId());
                } else {
                    System.err.println("Warning: Dependency " + depXmlId + " not found for task " + taskId);
                }
            }

            if (!realDependencyIds.isEmpty()) {
                currentTask.addRule(new DependencyRule(realDependencyIds));
            }
        }

        return tasks;
    }
}
