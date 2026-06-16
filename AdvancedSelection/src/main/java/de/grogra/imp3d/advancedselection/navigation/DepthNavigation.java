package de.grogra.imp3d.advancedselection.navigation;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

import de.grogra.graph.GraphUtils;
import de.grogra.graph.Path;
import de.grogra.graph.impl.Node;
import de.grogra.imp.PickElement;
import de.grogra.imp.PickList;
import de.grogra.imp.edit.ViewSelection;
import de.grogra.imp.viewhandler.HighlighterImpl;
import de.grogra.imp.viewhandler.ViewEventHandler;

public class DepthNavigation {

	private final ViewEventHandler viewHandler;
	private final ViewSelection viewSelection;	
	private final HighlighterImpl highlighter;
	
	private List<PickElement> storedPicks = new ArrayList<>();
	private PickList oldPickList = new PickList(10,true);
	private PickList currentPickList = new PickList (10, true);
	private PickElement currentPick;
	private int highlightIndex;
	
	//private final int MOUSE_OVER = 1, MOUSE_OVER_SELECTED = 2, SELECTED = 4;
	//private final int NOTHING = 0, HIGHLIGHTED = 1, SELECTED = 2;
	//private final int ALL_FLAGS = MOUSE_OVER | MOUSE_OVER_SELECTED | SELECTED;
	
	public DepthNavigation (ViewEventHandler vHandler, MouseEvent me) {
		this.viewHandler = vHandler;
		this.highlighter = (HighlighterImpl) this.viewHandler.getViewEventFactory().getHighlighter();
		this.viewSelection = ViewSelection.get(this.viewHandler.getView());
		System.err.println(highlighter.getClass().getName());
		System.err.println(highlighter.getClass().getResource(highlighter.getClass().getSimpleName() + ".class"));

	}
	
	// first method that is being invoked for the selection of layered nodes
//	private	void updatePicks (MouseEvent e) {
//			if(e == null) return;
//			
//			oldPickList = currentPickList;
//			highlighter.resetHighlight();
//			viewHandler.pick(e.getX(), e.getY(), currentPickList);
//			
////			for (int i = 0; i < oldPickList.getSize(); i++) {
////				System.err.println(oldPickList.getPath(i));	
////			}
////			System.err.println("--- --- ---");
////			for (int i = 0; i < currentPickList.getSize(); i++) {
////				System.err.println(currentPickList.getPath(i));	
////			}
////			System.err.println();
////			System.err.println("NEW NEW NEW NEW NEW");
////			System.err.println();
//			
//			if(!currentPickList.equals(oldPickList)) {
//				for (int i = 0; i < oldPickList.getSize(); i++) {
//					Path path = oldPickList.getPath(i);
//				    viewSelection.remove(ALL_FLAGS, path);
//				}
//				System.err.println(highlighter.getHighlightState());
//				highlighter.resetHighlight();
//			}
//	}
	
	
	protected void selectStoredPicks () {
		if(this.storedPicks.isEmpty()) return;

		Node[] nodes = new Node [storedPicks.size()];
		for(int i = 0; i < nodes.length; i++) {
			nodes[i] = (Node) storedPicks.get(i).getPath().getObject(-1);
		}
		viewHandler.getView().getWorkbench().select(nodes);
		highlighter.highlight(currentPickList, highlightIndex, null);
	}
	
//	void selectCurrentPick() {
//		if(currentPick != null) {
//			this.viewSelection.add(ViewSelection.SELECTED, currentPick.getPath());
//		}
//	}
//	
//	void selectedPickToMouseOver () {
//		if(currentPick != null) {
//			this.viewSelection.removeAndAdd(ViewSelection.SELECTED, ViewSelection.MOUSE_OVER, currentPick.getPath());
//		}
//	}
	
	void resetPick() {
		if(currentPick == null) return;
	}
	
//	void storeCurrentPick () {
//		if(currentPick != null && !storedPicks.contains(currentPick)) {
//			this.storedPicks.add(this.currentPick);
//			selectCurrentPick();
//		}
//	}
	
//	void discardCurrentPick () {
//		if(currentPick != null) {
//			this.storedPicks.remove(this.currentPick);
//			selectedPickToMouseOver();
//		}
//	}
	
	
	//this method should only calculate the next index and pass the index to the calculate highlight method,  
	// there, the 
	
	public int selectNextEntry (MouseWheelEvent e) {
		//selectedPickToMouseOver();
		
		int index = highlighter.getIndex();
		if(index == -1) {
			return 0;
		}
		int size = currentPickList.getSize();
		int nextIndex = (index - e.getWheelRotation() + size) % size;
		return nextIndex;

//		currentPickList.getItem(nextIndex, currentPick);
//		highlighter.highlight(currentPickList, nextIndex, null);
//		
		//selectCurrentPick();
		
	}
	
	public void highlightDepth(MouseWheelEvent me) {
		
		// Custom scroll-wheel depth navigation    
    	PickList pList = new PickList (10, true) ;
    	viewHandler.pick(me.getX(), me.getY(), pList);
    	if(!pList.equals(oldPickList)) {
    		highlightIndex = 0;
    		highlighter.resetHighlight();
    		oldPickList = pList;
    		viewHandler.setPick(pList);
    	}
    	if(oldPickList.getSize() > 0) {
    		highlightIndex = selectNextEntry((MouseWheelEvent) me);
    		highlighter.highlight(oldPickList, highlightIndex, null);
    		highlighter.setHighlightState(1);
    	}
    
    }
        // Optional: Add custom handling for other keys (e.g., SHIFT+CLICK)
}
	
	
//	private boolean isPickInPickList () {
//		if(currentPick == null || currentPickList == null || currentPickList.getSize() == 0) {
//			return false;
//		}
//		for(int i = 0; i < this.currentPickList.getSize(); i++) {
//			if(GraphUtils.equal(currentPick.getPath(),currentPickList.getPath(i))) {
//				return true;
//			}
//		}
//		return false;
//	}
	


