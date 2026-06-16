package de.grogra.imp3d.advancedselection.navigation;

import de.grogra.imp.viewhandler.HighlighterImpl;
import de.grogra.imp.viewhandler.ToolEventFactory;
import de.grogra.imp.viewhandler.ViewEventFactory;
import de.grogra.imp3d.DefaultView3DEventFactory;
import de.grogra.persistence.SCOType;

public class AdvancedSelectionEventFactory extends DefaultView3DEventFactory {

//enh:sco SCOType

	public AdvancedSelectionEventFactory () {
		super();
		this.navigatorFactory = new DepthNavigatorFactory();
		
	}

//enh:insert
//enh:begin
// NOTE: The following lines up to enh:end were generated automatically

	public static final Type $TYPE;


	public static class Type extends SCOType
	{
		public Type (Class c, de.grogra.persistence.SCOType supertype)
		{
			super (c, supertype);
		}

		public Type (AdvancedSelectionEventFactory representative, de.grogra.persistence.SCOType supertype)
		{
			super (representative, supertype);
		}

		Type (Class c)
		{
			super (c, SCOType.$TYPE);
		}


		static Field _addManagedField (Type t, String name, int modifiers, de.grogra.reflect.Type type, de.grogra.reflect.Type componentType, int id)
		{
			return t.addManagedField (name, modifiers, type, componentType, id);
		}

		@Override
		public Object newInstance ()
		{
			return new AdvancedSelectionEventFactory ();
		}

	}

	public de.grogra.persistence.ManageableType getManageableType ()
	{
		return $TYPE;
	}


	static
	{
		$TYPE = new Type (AdvancedSelectionEventFactory.class);
		$TYPE.validate ();
	}

//enh:end
}
