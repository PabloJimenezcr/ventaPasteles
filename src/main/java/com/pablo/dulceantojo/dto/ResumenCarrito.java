package com.pablo.dulceantojo.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumenCarrito(List<LineaCarrito> lineas, BigDecimal subtotal,
                             BigDecimal impuesto, BigDecimal envio, BigDecimal total) {}
