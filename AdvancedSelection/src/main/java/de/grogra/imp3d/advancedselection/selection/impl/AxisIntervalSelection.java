package de.grogra.imp3d.advancedselection.selection.impl;

import java.awt.datatransfer.SystemFlavorMap;
import java.util.ArrayList;
import java.util.List;

import javax.vecmath.Point3d;

import de.grogra.graph.impl.Node;
import de.grogra.imp3d.advancedselection.objects.Interval;
import de.grogra.imp3d.advancedselection.selection.Selection;
import de.grogra.rgg.Library;

public class AxisIntervalSelection extends Selection {
	
	public AxisIntervalSelection(Object obj) {
		if (!(obj instanceof Interval)) {
			return;
		}
		this.obj=obj;
	}

	@Override
	protected boolean acceptImpl(Node node) {
		return isInInterval(node, (Interval)obj);
	}
	
	public boolean isInInterval (Node node, Interval interval) {
		Point3d point = Library.location(node);	
		if(interval.getAxisMask() == 1) {
			if(interval.getStart() <= point.x && point.x < interval.getEnd()) {
				return true;
			}
		}
		if(interval.getAxisMask() == 2) {
			if(interval.getStart() <= point.y && point.y < interval.getEnd()) {
				return true;
			}
		}
		if(interval.getAxisMask() == 4) {
			if(interval.getStart() <= point.z && point.z < interval.getEnd()) {
				return true;
			}
		}
		return false;
	}
}
