package com.lollipopga.algorithm;

public abstract class Chromosome<C extends Chromosome<C>> {
	public abstract C[] crossoverSingle(C other);
	public abstract C[] crossoverUniform(C other);
	public abstract C mutateType1();
	public abstract C mutateType2();
	public abstract char[] decode();
}
