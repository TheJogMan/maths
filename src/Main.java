import maths.Maths;

public class Main
{
	public static void main(String[] args) throws Maths.ConstantProvider.UnsupportedType, Maths.ConstantProvider.NotConnected, Maths.ConstantProvider.ValueNotFound
	{
		Maths.ConstantProvider.connectToServer("http://constantprovider.com");
		
		long start = System.currentTimeMillis();
		
		Maths.NumberValue y = Maths.NumberValue.Initialize(Maths.NumberValue.NumberType.Float, "5");
		Maths.ArithmeticOperation xProducer = Maths.ArithmeticOperation.construct(Maths.ArithmeticOperation.OperationType.Multiply);
		xProducer.setA(y);
		xProducer.setB(Maths.ConstantProvider.getConstantAs("pi", Maths.NumberValue.NumberType.Float));
		Maths.NumberValue x = xProducer.execute().getResultAs(Maths.NumberValue.NumberType.Float);
		
		long duration = System.currentTimeMillis() - start;
		System.out.println("calculated " + x + " in " + duration + "ms");
	}
}