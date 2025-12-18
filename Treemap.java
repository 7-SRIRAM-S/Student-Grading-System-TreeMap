package JAVA;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

@SuppressWarnings("unused")
public class Treemap <K extends Comparable<K>,V>{
	private Node rootNode; // for the root Node
	private int size; // for maintaining size
	private static final boolean RED=true; // color the tree as red
	private static final boolean BLACK=false; // color the tree as black
	private int modCount=0; // prevent concurrentModification error
	
	// Inner class for Tree Node
	public class Node{
		K key; // stores key 
		V value; // stores value
		Node parent; // points the parent
		Node left; // points the left Node
		Node right; // points the right Node
		boolean color; // hold the color of current tree
		
		// constructor to create a Node
		Node(K key,V value,Node parent,boolean color){
			this.key=key;
			this.value=value;
			this.parent=parent;
			this.color=color;
		}
	}
	
// C: empty constructor
	
	public Treemap() {
		rootNode=null;
		size=0;
	}
	
// C: with existing treemap
	
	public Treemap(Treemap <K,V> otherMap) {
		rootNode=null;
		size=0;
		if(otherMap!=null) {
			for(K key:otherMap.keys()) {
				put(key,get(key));
			}
		}
		
	}
	
// putAll(another treemap)
	
	public void putAll(Treemap<K,V> newTree) {
		if(newTree!=null) {
			for(K k:newTree.keys()) {
				put(k,newTree.get(k));
			}
		}
	}
	
// iterator() with Entry
	
	public java.util.Iterator<Entry<K,V>> Iterator() {
		return new TreeMapIterator();
	}
	

// clone() without clonable interface

	public Treemap<K,V> clone(){
		Treemap<K,V> newTree=new Treemap<K,V>();
		newTree.rootNode=subCloneNode(this.rootNode,null);
		newTree.size=this.size;
		newTree.modCount=this.size;
		return newTree;
	}
	

	
// put(k,v) to add values
	
	public void put(K key,V value) {
		@SuppressWarnings("unused")
		Node insertedNode=insert(key,value,true);
		fixColors(insertedNode);
		size++;
		modCount++;
	}
	
// putIfAbsent(k,v) to add without replacement
	
	public boolean putIfAbsent(K key,V value) {
		@SuppressWarnings("unused")
		Node insertedNode=insert(key,value,false);
		if(insertedNode==null) {
			return false;
		}
		fixColors(insertedNode);
		size++;
		modCount++;
		return true;
	}
	
// set(k,v) [like update if updated return true]
	
	public boolean set(K key, V newValue) {
	    if (!hasKey(key)) {        
	        return false;        
	    }
	    Node currentNode = searchNode(rootNode, key);
	    currentNode.value = newValue;
	    modCount++;
	    return true;
	}

// floorKey (smaller value than current key) 
	
	public K floorKey(K key) {
		Node currentNode=rootNode;
		K result=null;
		
		while(currentNode!=null) {
			int comparedValue=key.compareTo(currentNode.key);
			if(comparedValue==0) {
				return currentNode.key;
			}
			else if(comparedValue>0) {
				result=currentNode.key;
				currentNode=currentNode.right;
			}
			else {
				currentNode=currentNode.left;
			}
		}
		return result;
	}
	
// ceilingKey (greater value than current key)
	
	public K ceilingKey(K key) {
		Node currentNode=rootNode;
		K result=null;
		
		while(currentNode!=null) {
			int comparedValue=key.compareTo(currentNode.key);
			if(comparedValue==0) {
				return currentNode.key;
			}
			else if(comparedValue<0) {
				result=currentNode.key;
				currentNode=currentNode.left;
			}
			else {
				currentNode=currentNode.right;
			}
		}
		return result;
	}
	
// remove(key)
	
	public void remove(K key) {
	    Node foundNode=searchNode(rootNode,key);
	    if (foundNode==null) {
	    	return;
	    }
	    deleteNode(foundNode);
	    size--;
		modCount++;
	}

// entries() [key,value]
	
	public ArrayList<Entry<K,V>> entries(){
		ArrayList<Entry<K,V>> list=new ArrayList<>();
		getData(rootNode,list);
		return list;
	}


	
	
	
// get(key) 
	
	public V get(K key){
		Node currentNode=rootNode;
		while(currentNode!=null) {
			int comparedValue=key.compareTo(currentNode.key);
			if(comparedValue>0) {
				currentNode=currentNode.right;
			}
			else if(comparedValue<0) {
				currentNode=currentNode.left;
			}
			else {
				return currentNode.value;
			}
		}
		return null;
	}
	
// keys()
	
	public ArrayList<K> keys(){
		ArrayList<K> keys=new ArrayList<>();
		getKeys(rootNode,keys);
		return keys;
	}
	
// values()
	
	public ArrayList<V> values(){
		ArrayList<V> values=new ArrayList<>();
		getValues(rootNode,values);
		return values;
	}
	
// hasKey() (containsKey() renamed)
	
	public boolean hasKey(K key) {
		return get(key)!=null;
	}
	
// getFirstKey() (left)
	
	@SuppressWarnings("null")
	public K getFirstKey() {
		if(rootNode==null) {
			return null;
		}
		Node currentNode=rootNode;
		while(currentNode.left!=null) {
			currentNode=currentNode.left;
		}
		return currentNode.key;
	}
	
// getLastKey() (right)
	
	@SuppressWarnings("null")
	public K getLastKey() {
		if(rootNode==null) {
			return null;
		}
		Node currentNode=rootNode;
		while(currentNode.right!=null) {
			currentNode=currentNode.right;
		}
		return currentNode.key;
	}
	
// size()
	
	public int size() {
		return size;
	}
	
// isEmpty()
	
	public boolean isEmpty() {
		return size==0;
	}
	
// clear()
	
	public void clear() {
		rootNode=null;
		size=0;
		modCount=0;
	}
	
// Clear(msg) => with message of ack
	
	public void clear(boolean msg) {
		rootNode=null;
		size=0;
		modCount=0;
		System.out.println("Cleared Successfully");
	}
	
// toString()
	
	@Override
	public String toString() {
		 StringBuilder sb = new StringBuilder();
		 sb.append("[");
		 traverseTree(rootNode, sb);
		 if(sb.length()>1) {
			 sb.setLength(sb.length()-2);
		 }
		 sb.append("]");
		 return sb.toString();
	}
	
// Helper for toString()
	
	private void traverseTree(Node currentNode,StringBuilder sb) {
		if(currentNode!=null) {
			traverseTree(currentNode.left,sb);
			sb.append("{ key:"+currentNode.key+", value:"+currentNode.value+" }, ");
			traverseTree(currentNode.right,sb);
		}
	}
	
	// Helper for clone() 
	
		private Node subCloneNode(Node currentNode,Node parent) {
			if(currentNode==null) {
				return null;
			}
			
			Node newNode=new Node(currentNode.key,currentNode.value,parent,currentNode.color);
			newNode.left=subCloneNode(currentNode.left,newNode);
			newNode.right=subCloneNode(currentNode.right,newNode);
			return newNode;
		}
		
// Helper for values()
	
	private void getValues(Node currentNode,ArrayList<V> values) {
		if(currentNode!=null) {
			getValues(currentNode.left,values);
			values.add(currentNode.value);
			getValues(currentNode.right,values);
		}
	}
	
// Helper for keys()
	
	private void getKeys(Node currentNode,ArrayList<K> keys){
		if(currentNode!=null) {
			getKeys(currentNode.left,keys);
			keys.add(currentNode.key);
			getKeys(currentNode.right,keys);
		}
		else {
			return;
		}
		
	}
	
	// Helper for entries()
	
		private void getData(Node currentNode,ArrayList<Entry<K,V>> list) {
			if(currentNode!=null) {
				getData(currentNode.left,list);
				list.add(new Entry<>(currentNode.key,currentNode.value));
				getData(currentNode.right,list);
			}
		}
		
		
		private Node searchNode(Node currentNode,K key) {
		    while(currentNode!= null) {
		        int comparedValue=key.compareTo(currentNode.key);
		        if(comparedValue<0) {
		        	currentNode=currentNode.left;
		        }
		        else if(comparedValue>0) {
		        	currentNode=currentNode.right;
		        }
		        else {
		        	return currentNode;
		        }
		    }
		    return null;
		}

// Helper for add values and putifAbsent
	
	private Node insert(K key,V value,boolean allowDuplicate) {
		if(rootNode==null) {
			rootNode=new Node(key,value,null,BLACK);
			return rootNode;
		}
		Node currentNode=rootNode;
		Node parent=null;
		int comparedValue=0;
		while(currentNode!=null) {
			parent=currentNode;
			comparedValue=key.compareTo(currentNode.key);
			if(comparedValue>0) {
				currentNode=currentNode.right;
			}
			else if(comparedValue<0) {
				currentNode=currentNode.left;
			}
			else {
				if(allowDuplicate) {
					currentNode.value=value;
					return currentNode;
				}
				else {
					return null;
				}
				
			}
		}
		
		Node child=new Node(key,value,parent,RED);
		if(comparedValue>0) {
			parent.right=child;
		}
		else {
			parent.left=child;
		}
		return child;
	}
	
// change the colors()
	
	private void fixColors(Node currentNode) {
		if(currentNode==rootNode) {
			currentNode.color=BLACK;
			return;
		}
		
		Node parent=currentNode.parent;
		if(parent.color==BLACK) {
			return;
		}
		
		Node grandParent=parent.parent;
		Node uncle=null;
		if(parent==grandParent.left) {
			uncle=grandParent.right;
		}
		else if(parent==grandParent.right) {
			uncle=grandParent.left;
		}
		
		if(uncle!=null&&uncle.color==RED) {
			uncle.color=BLACK;
			parent.color=BLACK;
			grandParent.color=RED;
			fixColors(grandParent);
		}
		else if(uncle==null||uncle.color==BLACK) {
			rotate(currentNode);
		}
		
	}

// rotation (rr,rl,lr,rl)
	private void rotate(Node node) {
		Node parent=node.parent;
		Node grandParent=parent.parent;
		
		// rr
		if(parent==grandParent.left&&node==parent.left) {
			parent.color=BLACK;
			grandParent.color=RED;
			
			rotateRight(grandParent);
		}
		
		// rl
		else if(parent==grandParent.right&&node==parent.right) {
			parent.color=BLACK;
			grandParent.color=RED;
			
			rotateLeft(grandParent);
		}
		
		// lr
		else if(parent==grandParent.left&&node==parent.right) {
			rotateLeft(parent);
			node=parent;
			parent=node.parent;
			
			node.color=BLACK;
			grandParent.color=RED;
			
			rotateRight(grandParent);
		}
		
		// rl
		else if(parent==grandParent.right&&node==parent.left) {
			rotateRight(parent);
			node=parent;
			parent=node.parent;

			
			node.color=BLACK;
			grandParent.color=RED;
			
			rotateLeft(grandParent);
		}
		
	}
	
// Helper for roatate left
	
	@SuppressWarnings("unused")
	private void rotateLeft(Node node) {
		Node rightNode=node.right;
		node.right=rightNode.left;
		
		if(rightNode.left!=null) {
			rightNode.left.parent=node;
		}
		
		rightNode.parent=node.parent;
		
		if(node.parent==null) {
			rootNode=rightNode;
		}
		else if(node.parent.left==node) {
			node.parent.left=rightNode;
		}
		else {
			node.parent.right=rightNode;
		}
		
		rightNode.left=node;
		node.parent=rightNode;
	}
	
// helper for roatate right
	
	@SuppressWarnings("unused")
	private void rotateRight(Node node) {
		Node leftNode=node.left;
		node.left=leftNode.right;
		
		if(leftNode.right!=null) {
			leftNode.right.parent=node;
		}
		
		leftNode.parent=node.parent;
		
		if(node.parent==null) {
			rootNode=leftNode;
		}
		else if(node.parent.left==node) {
			node.parent.left=leftNode;
		}
		else {
			node.parent.right=leftNode;
		}
		
		leftNode.right=node;
		node.parent=leftNode;
	}

	
// Helper for Remove Node
	
	private void deleteNode(Node node) {
	    Node currentNode = node;
	    boolean oldColor = node.color;

	    Node child;
	    if(currentNode.left!=null) {
	    	child=currentNode.left;
	    }
	    else {
	    	child=currentNode.right;
	    }
	    

	    if(child!=null){
	        replaceNode(node, child);
	        if (oldColor==BLACK) {
	            if(child.color==RED) {
	            	child.color = BLACK;
	            }
	            else {
	            	fixDoubleBlack(child);
	            }
	        }
	    } 
	    else {
	        if (node.parent==null) {
	            rootNode=null;
	        } 
	        else {
	            if(oldColor==BLACK) {
	            	fixDoubleBlack(node);
	            }
	            if(node.parent.left==node) {
	            	node.parent.left = null;
	            }
	            else {
	            	node.parent.right = null;
	            }
	        }
	    }
	}

// Replace Node for Deletion
	
	private void replaceNode(Node oldNode, Node newNode) {
	    newNode.parent = oldNode.parent;
	    if (oldNode.parent==null) {
	        rootNode=newNode;
	    } 
	    else if (oldNode.parent.left == oldNode) {
	        oldNode.parent.left = newNode;
	    } 
	    else {
	        oldNode.parent.right = newNode;
	    }
	}

// Fix DB Problem

	private void fixDoubleBlack(Node node) {
	    if(node==rootNode) {
	    	return;
	    }

	    Node uncle;
	    Node parent=node.parent;

	    if(node==parent.left) {
	    	uncle=parent.right;
	    }
	    else {
	    	uncle=parent.left;
	    }

	    if(uncle==null) {
	        fixDoubleBlack(parent);
	        return;
	    }


	    if(uncle.color==RED) {
	    	uncle.color = BLACK;
	        parent.color = RED;
	        if(uncle==parent.right) {
	        	rotateLeft(parent);
	        }
	        else {
	        	rotateRight(parent);
	        }
	        fixDoubleBlack(node);
	    } 
	   
	    else if((uncle.left==null||uncle.left.color==BLACK)&&(uncle.right==null||uncle.right.color==BLACK)) {
	    	uncle.color=RED;
	        if(parent.color==BLACK) {
	        	fixDoubleBlack(parent);
	        }
	        else {
	        	parent.color=BLACK;
	        }
	    } 
	
	    else {
	        if(uncle==parent.right) {
	            if(uncle.right!=null&&uncle.right.color==RED) {
	            	uncle.right.color=uncle.color;
	            	uncle.color=parent.color;
	                rotateLeft(parent);
	            } 
	            else {
	            	uncle.left.color = parent.color;
	                rotateRight(uncle);
	                rotateLeft(parent);
	            }
	        } 
	        else {
	            if(uncle.left!=null&&uncle.left.color==RED) {
	            	uncle.left.color=uncle.color;
	            	uncle.color=parent.color;
	                rotateRight(parent);
	            } else {
	            	uncle.right.color=parent.color;
	                rotateLeft(uncle);
	                rotateRight(parent);
	            }
	        }
	        parent.color=BLACK;
	    }
	}
	
	// Helping Internal iterator for the iterator()
	
		private class TreeMapIterator implements java.util.Iterator<Entry<K,V>>{
			Node next;
			Node lastReturned=null;
			int expectedModCount;
			
			TreeMapIterator(){
				expectedModCount=modCount;
				next=rootNode;
				if(next!=null) {
					while(next.left!=null) {
						next=next.left;
					}
				}
			}
			
			@Override
			public boolean hasNext() {
				return next!=null;
			}
			
			@Override
			public Entry<K,V> next(){
				checkForModification();
				if(next==null) {
					throw new NoSuchElementException();
				}
				lastReturned=next;
				next=getNextNode(next);
				return new Entry<>(lastReturned.key,lastReturned.value);
			}
			
			@Override
			public void remove() {
				checkForModification();
				if(lastReturned==null) {
					throw new IllegalStateException();
				}
				Treemap.this.remove(lastReturned.key);
				lastReturned=null;
				expectedModCount=modCount;
			}
			
			private void checkForModification() {
				if(modCount!=expectedModCount) {
					throw new ConcurrentModificationException();
				}
			}
			
		}

	// helper for iterator (successor search)

		private Node getNextNode(Node node) {
			if(node==null) {
				return null;
			}
			
			if(node.right!=null) {
				Node currentNode=node.right;
				while(currentNode.left!=null) {
					currentNode=currentNode.left;
				}
				return currentNode;
			}
			
			Node parent=node.parent;
			Node currentNode=node;
			
			while(parent!=null&&currentNode==parent.right) {
				currentNode=parent;
				parent=parent.parent;
			}
			
			return parent;
		}

}
// Entry for iterator purpose
class Entry<K,V>{
	K key;
	V value;
	
	Entry(K key,V value){
		this.key=key;
		this.value=value;
	}
	
	public K getKey() {
		return key;
	}
	
	public V getValue() {
		return value;
	}
	
	@Override
	public String toString() {
		return key+"=>"+value;
	}
}

