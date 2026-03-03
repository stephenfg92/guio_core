package org.guio.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.Iterator;

public record RListaImutavel<T>(List<T> elementos) implements Iterable<T> {

    public RListaImutavel(List<T> elementos) {
        this.elementos = Collections.unmodifiableList(
            new ArrayList<>(Objects.requireNonNull(elementos, "A lista de elementos não pode ser nula"))
        );
    }

    public static <T> RListaImutavel<T> vazia() {
        return new RListaImutavel<>(Collections.emptyList());
    }

    @SafeVarargs
    public static <T> RListaImutavel<T> of(T... elementos) {
        List<T> lista = new ArrayList<>(elementos.length);
        Collections.addAll(lista, elementos);
        return new RListaImutavel<>(lista);
    }

    public int size() {
        return elementos.size();
    }

    public boolean isEmpty() {
        return elementos.isEmpty();
    }

    public T get(int indice) {
        return elementos.get(indice);
    }

    public RListaImutavel<T> add(T elemento) {
        List<T> novaLista = new ArrayList<>(elementos);
        novaLista.add(elemento);
        return new RListaImutavel<>(novaLista);
    }

    @Override
    public Iterator<T> iterator() {
        return elementos.iterator();
    }
    
    public Stream<T> stream() {
        return elementos.stream();
    }
    
    public RListaImutavel<T> removeAll(Collection<? extends T> elementosParaRemover) {
        Objects.requireNonNull(elementosParaRemover, "A coleção de elementos para remover não pode ser nula");
        
        List<T> novaLista = new ArrayList<>(elementos);
        novaLista.removeAll(elementosParaRemover);
        return new RListaImutavel<>(novaLista);
    }
    
    public RListaImutavel<T> removeAll(RListaImutavel<? extends T> elementosParaRemover) {
        Objects.requireNonNull(elementosParaRemover, "A RListaImutavel de elementos para remover não pode ser nula");
        return removeAll(elementosParaRemover.elementos);
    }
    
    public boolean contains(T elemento) {
        return elementos.contains(elemento);
    }
}