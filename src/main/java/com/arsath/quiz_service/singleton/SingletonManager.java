package com.arsath.quiz_service.singleton;

import java.util.HashMap;
import java.util.Map;

/**
 * Singleton Registry/Manager class for managing all singleton instances in the application.
 * This provides a centralized way to access and manage singleton objects.
 *
 * Features:
 * - Centralized singleton management
 * - Registry pattern implementation
 * - Thread-safe operations
 */
public class SingletonManager {

	private static SingletonManager instance;
	private static final Object lock = new Object();

	private Map<String, Object> singletonRegistry;

	// Private constructor to prevent instantiation
	private SingletonManager() {
		singletonRegistry = new HashMap<>();
	}

	/**
	 * Get the singleton instance of SingletonManager
	 * Uses double-checked locking for optimal performance and thread-safety
	 *
	 * @return The unique instance of SingletonManager
	 */
	public static SingletonManager getInstance() {
		if (instance == null) {
			synchronized (lock) {
				if (instance == null) {
					instance = new SingletonManager();
				}
			}
		}
		return instance;
	}

	/**
	 * Register a singleton instance in the registry
	 *
	 * @param key The unique identifier for the singleton
	 * @param singleton The singleton object to register
	 */
	public void registerSingleton(String key, Object singleton) {
		synchronized (lock) {
			if (singletonRegistry.containsKey(key)) {
				throw new IllegalArgumentException("Singleton with key '" + key + "' is already registered");
			}
			singletonRegistry.put(key, singleton);
		}
	}

	/**
	 * Retrieve a singleton instance from the registry
	 *
	 * @param key The unique identifier for the singleton
	 * @return The singleton object, or null if not found
	 */
	public Object getSingleton(String key) {
		synchronized (lock) {
			return singletonRegistry.get(key);
		}
	}

	/**
	 * Check if a singleton is registered
	 *
	 * @param key The unique identifier for the singleton
	 * @return true if registered, false otherwise
	 */
	public boolean isSingletonRegistered(String key) {
		synchronized (lock) {
			return singletonRegistry.containsKey(key);
		}
	}

	/**
	 * Remove a singleton from the registry
	 *
	 * @param key The unique identifier for the singleton
	 * @return true if removed, false if not found
	 */
	public boolean removeSingleton(String key) {
		synchronized (lock) {
			return singletonRegistry.remove(key) != null;
		}
	}

	/**
	 * Clear all registered singletons
	 */
	public void clearAll() {
		synchronized (lock) {
			singletonRegistry.clear();
		}
	}

	/**
	 * Get the count of registered singletons
	 *
	 * @return The number of registered singletons
	 */
	public int getSingletonCount() {
		synchronized (lock) {
			return singletonRegistry.size();
		}
	}
}

