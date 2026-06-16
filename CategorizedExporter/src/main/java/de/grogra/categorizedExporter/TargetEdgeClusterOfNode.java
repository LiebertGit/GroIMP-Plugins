package de.grogra.categorizedExporter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.grogra.graph.Graph;
import de.grogra.graph.impl.Edge;
import de.grogra.graph.impl.Node;

public class TargetEdgeClusterOfNode {

	
	private static HashMap<Integer, List<Edge>> hmap = new HashMap<Integer,List<Edge>>();
	private static List<Integer> geometricalIds = new ArrayList<>();
	private static Graph graph;
	
	public TargetEdgeClusterOfNode (){
	}
	
	public void initEdgeMap (Object object, int edgeBits) {
			
		if(!(object instanceof Node)) {
			return;
		}
		Node node = (Node ) object;
		this.graph = node.getGraph();
		
		int nodeId = (int) node.getId();
		//dont recurse over the same node twice
		if(this.hmap.containsKey(nodeId)){
			return;
		}
		List<Edge> targetingEdges = new ArrayList<>();
		this.hmap.put(nodeId,targetingEdges);
		
		for(Edge e = node.getFirstEdge(); e != null; e = e.getNext(node)) {
			if(e.getSource()==node && e.getEdgeBits()==edgeBits) {
				if(!targetingEdges.contains(e)) {
					if(e instanceof Node) {
						targetingEdges.add(e.getTarget());
					} else {
						targetingEdges.add(e);
					}
				}
			initEdgeMap(e.getTarget(), edgeBits);	
			}
			if(e.getTarget()==node && e.getEdgeBits() == edgeBits) {
				initEdgeMap(e.getSource(), edgeBits);	
			}
		}
	}
	
	public HashMap<Integer, List<Integer>> getTargetEdgeCluster () {
		HashMap <Integer, List<Integer>> clusterIdMap = new HashMap <>();
		
		for (Map.Entry<Integer, List<Edge>> entry : this.hmap.entrySet()) {
			int k = entry.getKey();
			List<Edge> edgeList = entry.getValue();
			List<Integer> targetIdList = new ArrayList<>();
			
			for (Edge edge : edgeList) {
				if(!(edge instanceof Node)) {
					targetIdList.add((int) edge.getTarget().getId());
				} else {
					targetIdList.add((int)((Node)edge).getId());
				}	
			}
			if(targetIdList.isEmpty()) {
				clusterIdMap.put(k, null);
			}
			clusterIdMap.put(k,targetIdList);
		}
		return clusterIdMap;
	}
	
	public void clearEdgeCluster () {
		this.hmap.clear();
	}
	
	public void removeEmptyTargets() {
	    if (hmap.isEmpty()) {
	        return;
	    }

	    Iterator<Map.Entry<Integer, List<Edge>>> iterator = hmap.entrySet().iterator();
	    while (iterator.hasNext()) {
	        Map.Entry<Integer, List<Edge>> entry = iterator.next();
	        List<Edge> edgeList = entry.getValue();
	        if (edgeList == null || edgeList.isEmpty()) {
	            iterator.remove();
	        }
	    }
	}
	
	private static void getAllGeometricalChildren (Node node, List<Integer> result) {
		
		for(Edge e = node.getFirstEdge(); e != null; e = e.getNext(node)) {
			if(e.getSource() == node && e.getEdgeBits() == Graph.REFINEMENT_EDGE) {
				int id = (int) ((Node) e.getTarget()).getId();
				if(!result.contains(id)) {
					getAllGeometricalChildren(e.getTarget(), result);
					if(geometricalIds.contains(id)) {
						result.add(0,id);
					}
				}
			}
		}
	}
	
	public List<Integer> getCatGeometricalIds(Object object) {
		Node n = (Node) this.graph.getNodeForId((Integer) object);
		List<Integer> result = new ArrayList<Integer>();
		getAllGeometricalChildren(n,result);
		if(result.size()==0) {
			return null;
		}
		return result;
	}

	public void addGeometricalId (int id) {
		if(!this.geometricalIds.contains(id)) {
			this.geometricalIds.add(id);
		}
	}
	
	public List<Integer> getGeometricalIds () {
		return this.geometricalIds;
	}
	
	public void clearGeometricalId() {
		this.geometricalIds.clear();
	}
}
