package com.chunkvision.advchunkvis.perf;

import com.chunkvision.advchunkvis.inspect.ChunkInspectionData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Bounded, access-ordered (LRU) cache of per-chunk inspection
 * results, keyed by a packed {@code (dimensionId, chunkX, chunkZ)}
 * key. Keeping this cache means the renderer and GUI never have to
 * re-walk a chunk's block storage every frame - only when the
 * background sampler decides a chunk's entry is stale.
 */
public class ChunkDataCache {

	private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
	private LinkedHashMap<Long, ChunkInspectionData> map;
	private int capacity;

	public ChunkDataCache(int initialCapacity) {
		this.capacity = Math.max(16, initialCapacity);
		this.map = newBackingMap(this.capacity);
	}

	private LinkedHashMap<Long, ChunkInspectionData> newBackingMap(int cap) {
		return new LinkedHashMap<>(Math.min(cap, 4096) * 4 / 3 + 1, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, ChunkInspectionData> eldest) {
				return size() > capacity;
			}
		};
	}

	public static long key(int chunkX, int chunkZ, int dimensionHash) {
		long kx = chunkX & 0xFFFFFFFFL;
		long kz = chunkZ & 0xFFFFFFFFL;
		long kd = dimensionHash & 0xFFL;
		return (kd << 56) | (kx << 28) | kz;
	}

	public void resize(int newCapacity) {
		lock.writeLock().lock();
		try {
			this.capacity = Math.max(16, newCapacity);
			LinkedHashMap<Long, ChunkInspectionData> replacement = newBackingMap(this.capacity);
			replacement.putAll(map);
			while (replacement.size() > this.capacity) {
				// Trim oldest entries down to the new capacity.
				var it = replacement.entrySet().iterator();
				if (it.hasNext()) {
					it.next();
					it.remove();
				} else {
					break;
				}
			}
			this.map = replacement;
		} finally {
			lock.writeLock().unlock();
		}
	}

	public ChunkInspectionData get(long key) {
		lock.readLock().lock();
		try {
			return map.get(key);
		} finally {
			lock.readLock().unlock();
		}
	}

	public void put(long key, ChunkInspectionData data) {
		lock.writeLock().lock();
		try {
			map.put(key, data);
		} finally {
			lock.writeLock().unlock();
		}
	}

	public boolean contains(long key) {
		lock.readLock().lock();
		try {
			return map.containsKey(key);
		} finally {
			lock.readLock().unlock();
		}
	}

	public void invalidate(long key) {
		lock.writeLock().lock();
		try {
			map.remove(key);
		} finally {
			lock.writeLock().unlock();
		}
	}

	public void clear() {
		lock.writeLock().lock();
		try {
			map.clear();
		} finally {
			lock.writeLock().unlock();
		}
	}

	public int size() {
		lock.readLock().lock();
		try {
			return map.size();
		} finally {
			lock.readLock().unlock();
		}
	}

	public int capacity() {
		return capacity;
	}
}
