<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\ExecuteController;

/**
 * @OA\Info(
 *     title="Laravel Octane HiLoad API",
 *     version="1.0.0"
 * )
 */

Route::get('/execute', [ExecuteController::class, 'execute']);

Route::get('/', function () {
    return response()->json(['message' => 'Laravel Octane HiLoad API']);
});
