package com.pablo.dulceantojo.dto;

import com.pablo.dulceantojo.domain.Postre;
import java.math.BigDecimal;

public record LineaCarrito(Postre postre, Integer cantidad, BigDecimal totalLinea) {}
