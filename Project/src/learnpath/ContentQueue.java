package learnpath;

import java.util.LinkedList;
import java.util.Queue;

public class ContentQueue {
	
	private Queue<Module> moduleQueue = new LinkedList<>();
	
	public void enqueueModule(Module module) {
		moduleQueue.add(module);
	}
	
	public Module deliverNext() { 
		return moduleQueue.poll(); 
	}
	public boolean isEmpty() { 
		return moduleQueue.isEmpty(); 
	}
	
}