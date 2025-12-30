package maths;

import org.jetbrains.annotations.*;

public class Maths
{
	public static class NumberValue
	{
		public final NumberType type;
		private Number value;
		
		private NumberValue(@NotNull NumberType type)
		{
			this.type = type;
		}
		
		public void set(@NotNull String value)
		{
			this.value = type.parser.parse(value);
		}
		
		public void set(@NotNull NumberValue value)
		{
			set(value.toString());
		}
		
		public String toString()
		{
			return value.toString();
		}
		
		public NumberValue copy()
		{
			return NumberValue.Initialize(type, toString());
		}
		
		public static NumberValue Initialize(@NotNull NumberType type, @NotNull String value)
		{
			NumberValue numberValue = new NumberValue(type);
			numberValue.set(value);
			return numberValue;
		}
		
		public static class NumberType<Type extends Number>
		{
			public static final NumberType<java.lang.Byte> Byte = new NumberType<>("Byte", java.lang.Byte::parseByte);
			public static final NumberType<java.lang.Short> Short = new NumberType<>("Short", java.lang.Short::parseShort);
			public static final NumberType<java.lang.Integer> Integer = new NumberType<>("Integer", java.lang.Integer::parseInt);
			public static final NumberType<java.lang.Long> Long = new NumberType<>("Long", java.lang.Long::parseLong);
			public static final NumberType<java.lang.Float> Float = new NumberType<>("Float", java.lang.Float::parseFloat);
			public static final NumberType<java.lang.Double> Double = new NumberType<>("Double", java.lang.Double::parseDouble);
			
			public final String name;
			private final Parser parser;
			
			private NumberType(@NotNull String name, @NotNull Parser<Type> parser)
			{
				this.name = name;
				this.parser = parser;
			}
			
			public boolean is(NumberType<?> type)
			{
				return this.equals(type);
			}
			
			private interface Parser<Type extends Number>
			{
				Type parse(@NotNull String value);
			}
		}
	}
	
	public static class ArithmeticOperation
	{
		public final OperationType type;
		private NumberValue a = NumberValue.Initialize(NumberValue.NumberType.Byte, "0");
		private NumberValue b = NumberValue.Initialize(NumberValue.NumberType.Byte, "0");
		
		public static ArithmeticOperation construct(@NotNull OperationType type)
		{
			return new ArithmeticOperation(type);
		}
		
		private ArithmeticOperation(@NotNull OperationType type)
		{
			this.type = type;
		}
		
		public void setA(@NotNull NumberValue a)
		{
			this.a = a.copy();
		}
		
		public void setB(@NotNull NumberValue b)
		{
			this.b = b.copy();
		}
		
		public ArithmeticResult execute()
		{
			try
			{
				String result = type.operator.operate(a, b);
				return new ArithmeticResult(type, a.copy(), b.copy(), result);
			}
			catch (Exception error)
			{
				return new ArithmeticResult(type, a.copy(), b.copy(), error);
			}
		}
		
		public static class ArithmeticResult
		{
			private final Exception error;
			private final OperationType operation;
			private final NumberValue a;
			private final NumberValue b;
			private final String result;
			
			private ArithmeticResult(@NotNull OperationType operation, @NotNull NumberValue a, @NotNull NumberValue b, @NotNull String result)
			{
				this.operation = operation;
				this.a = a;
				this.b = b;
				this.result = result;
				error = null;
			}
			
			private ArithmeticResult(@NotNull OperationType operation, @NotNull NumberValue a, @NotNull NumberValue b, @NotNull Exception error)
			{
				this.operation = operation;
				this.a = a;
				this.b = b;
				this.error = error;
				result = null;
			}
			
			public NumberValue a()
			{
				return a.copy();
			}
			
			public NumberValue b()
			{
				return b.copy();
			}
			
			public OperationType operation()
			{
				return operation;
			}
			
			public boolean wasSuccessful()
			{
				return error != null;
			}
			
			public Exception getError()
			{
				if (wasSuccessful())
					throw new IllegalStateException("There was no error");
				else
					return error;
			}
			
			public NumberValue getResultAs(@NotNull NumberValue.NumberType type)
			{
				if (wasSuccessful())
					return NumberValue.Initialize(type, result);
				else
					throw new IllegalStateException("There was an error");
			}
		}
		
		public static class OperationType
		{
			public static final OperationType Multiply = new OperationType("Multiply", new MultiplicationOperator());
			public static final OperationType Divide = new OperationType("Divide", new DivisionOperator());
			public static final OperationType Add = new OperationType("Add", new AdditionOperator());
			public static final OperationType Subtract = new OperationType("Subtract", new SubtractionOperator());
			
			public final String name;
			private final Operator operator;
			
			private OperationType(@NotNull String name, @NotNull Operator operator)
			{
				this.name = name;
				this.operator = operator;
			}
			
			public static class UnsupportedType extends Exception
			{
				public final OperationType operation;
				public final NumberValue.NumberType unsupportedType;
				
				public UnsupportedType(@NotNull OperationType operation, @NotNull NumberValue.NumberType unsupportedType)
				{
					super(unsupportedType.name + " is not supported in " + operation + " operations.");
					this.operation = operation;
					this.unsupportedType = unsupportedType;
				}
			}
			
			private interface Operator
			{
				String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType;
			}
			
			private static class MultiplicationOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() * b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() * b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() * b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() * b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() * b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() * b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class DivisionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() / b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() / b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() / b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() / b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() / b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() / b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class AdditionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() + b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() + b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() + b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() + b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() + b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() + b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
			
			private static class SubtractionOperator implements Operator
			{
				@Override
				public String operate(@NotNull NumberValue a, @NotNull NumberValue b) throws UnsupportedType
				{
					if (a.type.is(NumberValue.NumberType.Byte))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.byteValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.byteValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.byteValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.byteValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.byteValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.byteValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Short))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.shortValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.shortValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.shortValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.shortValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.shortValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.shortValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Integer))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.intValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.intValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.intValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.intValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.intValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.intValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Long))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.longValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.longValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.longValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.longValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.longValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.longValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Float))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.floatValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.floatValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.floatValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.floatValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.floatValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.floatValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else if (a.type.is(NumberValue.NumberType.Double))
					{
						if (b.type.is(NumberValue.NumberType.Byte))
							return "" + (a.value.doubleValue() - b.value.byteValue());
						else if (b.type.is(NumberValue.NumberType.Short))
							return "" + (a.value.doubleValue() - b.value.shortValue());
						else if (b.type.is(NumberValue.NumberType.Integer))
							return "" + (a.value.doubleValue() - b.value.intValue());
						else if (b.type.is(NumberValue.NumberType.Long))
							return "" + (a.value.doubleValue() - b.value.longValue());
						else if (b.type.is(NumberValue.NumberType.Float))
							return "" + (a.value.doubleValue() - b.value.floatValue());
						else if (b.type.is(NumberValue.NumberType.Double))
							return "" + (a.value.doubleValue() - b.value.doubleValue());
						else
							throw new UnsupportedType(Multiply, b.type);
					}
					else
						throw new UnsupportedType(Multiply, a.type);
				}
			}
		}
	}
}