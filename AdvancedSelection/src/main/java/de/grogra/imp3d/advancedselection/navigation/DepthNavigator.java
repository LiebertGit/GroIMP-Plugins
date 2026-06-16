
/*
 * Copyright (C) 2002 - 2007 Lehrstuhl Grafische Systeme, BTU Cottbus
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 3
 * of the License, or any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package de.grogra.imp3d.advancedselection.navigation;

import java.util.EventObject;

import java.awt.event.*;

import de.grogra.graph.GraphUtils;
import de.grogra.imp.*;
import de.grogra.imp.viewhandler.NavigatorEvent;
import de.grogra.imp.viewhandler.ViewEventHandler;

import de.grogra.imp.viewhandler.HighlighterImpl;


        



public class DepthNavigator implements NavigatorEvent
{
	protected final ViewEventHandler vHandler;
	protected int lastX, lastY;
	protected DepthNavigation mws;
	
	public DepthNavigator (ViewEventHandler h, java.util.EventObject e)
	{
		vHandler = h;
		lastX = ((MouseEvent) e).getX ();
		lastY = ((MouseEvent) e).getY ();
		mws = new DepthNavigation (vHandler, (MouseEvent) e);
		System.err.println(HighlighterImpl.class.getProtectionDomain().getCodeSource().getLocation());
	}
	
	public void dispose () {
	}

	public void eventOccured (EventObject e)
	{
		if(e == null) { return; }
		
		if (e instanceof MouseWheelEvent) {
			mws.highlightDepth((MouseWheelEvent) e);
			mws.highlightDepth((MouseWheelEvent) e);
			mws.highlightDepth((MouseWheelEvent) e);
		} else if (e instanceof MouseEvent){
			
			MouseEvent mouseEvent = (MouseEvent) e;
			boolean isShiftDown = ((InputEvent) e).isShiftDown();
			int mouseEventButton = mouseEvent.getButton();
			int mouseEventID = mouseEvent.getID();
			
				if (mouseEventButton == MouseEvent.BUTTON1 && isShiftDown) {
					//mws.storeCurrentPick();	
					mws.selectStoredPicks();
				}
				if (mouseEventButton == MouseEvent.BUTTON3 && isShiftDown) {
					//mws.discardCurrentPick();
					mws.selectStoredPicks();
				}
				if (mouseEventID == MouseEvent.MOUSE_RELEASED) {
					this.vHandler.disposeEvent(null);
				}	
				if (mouseEventID == MouseEvent.MOUSE_MOVED) {
					this.vHandler.getViewEventFactory().getHighlighter().resetHighlight();
					vHandler.disposeEvent(null);
				}
				if (mouseEventID ==	MouseEvent.MOUSE_DRAGGED) {
					this.vHandler.disposeEvent(null);
				}
			}
	}
	

}
	